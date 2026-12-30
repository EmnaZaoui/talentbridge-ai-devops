#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"

kubectl create namespace monitoring --dry-run=client -o yaml | kubectl apply -f -

kubectl -n monitoring get secret grafana-auth >/dev/null 2>&1 ||
  kubectl -n monitoring create secret generic grafana-auth \
    --from-literal=admin-user=admin --from-literal=admin-password=$(openssl rand -hex 12)

helm repo add prometheus-community https://prometheus-community.github.io/helm-charts
helm repo add grafana-community https://grafana-community.github.io/helm-charts
helm repo update

helm upgrade --install prometheus prometheus-community/prometheus \
  -n monitoring --version 31.0.2 -f prometheus-values.yaml --wait
helm upgrade --install grafana grafana-community/grafana \
  -n monitoring --version 14.8.0 -f grafana-values.yaml --wait

kubectl -n monitoring create configmap talentbridge-dashboard \
  --from-file=talentbridge-dashboard.json --dry-run=client -o yaml | kubectl apply -f -
kubectl -n monitoring label configmap talentbridge-dashboard grafana_dashboard=1 --overwrite
kubectl -n monitoring get pods
