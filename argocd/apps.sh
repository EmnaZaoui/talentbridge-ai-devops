#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
REPO=${1:?Usage: apps.sh URL_DEPOT MON_IP}
IP=${2:?Usage: apps.sh URL_DEPOT MON_IP}
mkdir -p apps

for app in infra discovery-service auth-service job-service recruitment-service agent-service gateway-service web; do
  prune=true; [ "$app" = infra ] && prune=false
  params=""
  [ "$app" = web ] && params=$'\n      parameters:\n        - name: service.allowedCidr\n          value: '"$IP/32"
  cat > "apps/$app.yaml" <<EOF
apiVersion: argoproj.io/v1alpha1
kind: Application
metadata:
  name: $app
  namespace: argocd
spec:
  project: default
  source:
    repoURL: $REPO
    targetRevision: main
    path: helm/$app
    helm:
      valueFiles: [values.yaml, ../environments/aws.yaml]$params
  destination:
    server: https://kubernetes.default.svc
    namespace: talentbridge
  syncPolicy:
    automated: { prune: $prune, selfHeal: true }
    syncOptions: [CreateNamespace=true]
EOF
done
kubectl apply -f apps/