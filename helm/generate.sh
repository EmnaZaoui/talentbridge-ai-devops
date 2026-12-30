#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
ACCOUNT=$(aws sts get-caller-identity --query Account --output text)
sed -i "s/ACCOUNT_ID/$ACCOUNT/" environments/aws.yaml

chart() { # nom
  mkdir -p "$1/templates"
  cp _templates/*.yaml "$1/templates/"
  printf 'apiVersion: v2\nname: %s\nversion: 1.0.0\n' "$1" > "$1/Chart.yaml"
}

java() { # nom port mémoire secret(oui|non)
  chart "$1"
  local secret=""
  [ "$4" = oui ] && secret=$'\n  - secretRef: { name: talentbridge-secrets }'
  local strategy=RollingUpdate security="{ runAsNonRoot: true, runAsUser: 10001 }" persistence="{ enabled: false }"
  if [ "$1" = recruitment-service ]; then
    strategy=Recreate
    security="{ runAsNonRoot: true, runAsUser: 10001, fsGroup: 10001 }"
    persistence="{ enabled: true, claim: cv-storage, size: 2Gi, mountPath: /app/storage/cvs }"
  fi
  cat > "$1/values.yaml" <<EOF
replicaCount: 1
strategy: $strategy
image: { tag: "" }
containerPort: $2
service: { type: ClusterIP, port: $2 }
podSecurityContext: $security
envFrom:
  - configMapRef: { name: talentbridge-config }$secret
resources:
  requests: { cpu: 100m, memory: 450Mi }
  limits: { memory: $3 }
startupProbe:
  httpGet: { path: /actuator/health/liveness, port: $2 }
  periodSeconds: 10
  failureThreshold: 30
livenessProbe:
  httpGet: { path: /actuator/health/liveness, port: $2 }
readinessProbe:
  httpGet: { path: /actuator/health/readiness, port: $2 }
persistence: $persistence
EOF
}

java discovery-service 8761 768Mi non
java gateway-service 8080 768Mi non
java auth-service 8081 768Mi oui
java job-service 8082 768Mi oui
java recruitment-service 8083 768Mi oui
java agent-service 8084 1Gi oui

chart web
cat > web/values.yaml <<'EOF'
replicaCount: 2
strategy: RollingUpdate
image: { tag: "" }
containerPort: 8080
service:
  type: LoadBalancer
  port: 80
  allowedCidr: ""
  annotations:
    service.beta.kubernetes.io/aws-load-balancer-connection-idle-timeout: "900"
podSecurityContext: { runAsNonRoot: true, runAsUser: 101 }
env:
  - name: GATEWAY_URL
    value: http://gateway-service.talentbridge.svc.cluster.local:8080
resources:
  requests: { cpu: 25m, memory: 32Mi }
  limits: { memory: 128Mi }
livenessProbe:
  httpGet: { path: /healthz, port: 8080 }
readinessProbe:
  httpGet: { path: /healthz, port: 8080 }
persistence: { enabled: false }
EOF

# PostgreSQL et Ollama : mêmes manifestes qu'au module 3
mkdir -p infra/templates
sed 's/storageClassName: tb-gp3/storageClassName: {{ .Values.global.storageClass }}/' \
  ../k8s/data.yaml > infra/templates/data.yaml
echo "Charts générés"