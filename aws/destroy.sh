#!/bin/bash
set -euo pipefail
REGION=us-east-1
CLUSTER=talentbridge
read -rp "Supprimer le cluster ET les données ? (oui) " ok
[ "$ok" = oui ] || exit 1
aws eks update-kubeconfig --name $CLUSTER --region $REGION

kubectl delete applications --all -n argocd --ignore-not-found || true
helm uninstall grafana prometheus -n monitoring || true
kubectl delete namespace talentbridge monitoring argocd --ignore-not-found
echo "Attente de la suppression des disques"
for _ in $(seq 30); do [ -z "$(kubectl get pv -o name)" ] && break; sleep 10; done
eksctl delete cluster --name $CLUSTER --region $REGION --wait

if [ "${1:-}" = --ecr ]; then
  for s in discovery-service gateway-service auth-service job-service recruitment-service agent-service web; do
    aws ecr delete-repository --region $REGION --repository-name talentbridge/$s --force >/dev/null || true
  done
fi

echo "Contrôle : les listes suivantes doivent être vides"
aws eks list-clusters --region $REGION
aws ec2 describe-instances --region $REGION --filters Name=instance-state-name,Values=running,stopped \
  --query 'Reservations[].Instances[].InstanceId'
aws ec2 describe-volumes --region $REGION --query 'Volumes[].VolumeId'
aws elb describe-load-balancers --region $REGION --query 'LoadBalancerDescriptions[].LoadBalancerName'
aws ec2 describe-addresses --region $REGION --query 'Addresses[].PublicIp'
