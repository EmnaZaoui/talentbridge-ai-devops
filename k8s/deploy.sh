#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
TAG=${1:?Usage: deploy.sh TAG MON_IP}
MY_IP=${2:?Usage: deploy.sh TAG MON_IP}
NS=talentbridge
REGISTRY=$(aws sts get-caller-identity --query Account --output text).dkr.ecr.us-east-1.amazonaws.com/talentbridge

kubectl apply -f base.yaml
# secrets générés une seule fois, jamais dans Git
kubectl -n $NS get secret talentbridge-secrets >/dev/null 2>&1 ||
  kubectl -n $NS create secret generic talentbridge-secrets \
    --from-literal=DB_PASSWORD=$(openssl rand -hex 16) \
    --from-literal=JWT_SECRET=$(openssl rand -hex 32)

kubectl apply -f data.yaml
kubectl -n $NS rollout status statefulset/postgres --timeout=5m
kubectl -n $NS rollout status deployment/ollama --timeout=10m
kubectl -n $NS exec deploy/ollama -- ollama pull llama3.2:3b
kubectl -n $NS exec deploy/ollama -- ollama pull nomic-embed-text

mkdir -p rendered
render() { # nom port mémoire secret
  sed -e "s|__NAME__|$1|g" -e "s|__PORT__|$2|g" -e "s|__MEM__|$3|g" -e "s|__SECRET__|$4|g" \
      -e "s|__IMAGE__|$REGISTRY/$1:$TAG|g" service.tpl.yaml > rendered/$1.yaml
}
render discovery-service 8761 768Mi none
render auth-service 8081 768Mi talentbridge-secrets
render job-service 8082 768Mi talentbridge-secrets
render agent-service 8084 1Gi talentbridge-secrets
render gateway-service 8080 768Mi none
sed "s|__IMAGE__|$REGISTRY/recruitment-service:$TAG|" recruitment.yaml > rendered/recruitment-service.yaml
sed -e "s|__IMAGE__|$REGISTRY/web:$TAG|" -e "s|__MY_IP__|$MY_IP|" web.yaml > rendered/web.yaml

kubectl apply -f rendered/discovery-service.yaml
kubectl -n $NS rollout status deployment/discovery-service --timeout=6m
kubectl apply -f rendered/
for d in auth-service job-service recruitment-service agent-service gateway-service web; do
  kubectl -n $NS rollout status deployment/$d --timeout=8m
done
kubectl -n $NS get svc web