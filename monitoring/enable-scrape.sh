#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")/../helm"
for entry in discovery-service:8761 gateway-service:8080 auth-service:8081 \
             job-service:8082 recruitment-service:8083 agent-service:8084; do
  name=${entry%:*}; port=${entry#*:}
  cp _templates/deployment.yaml $name/templates/
  grep -q '^podAnnotations:' $name/values.yaml || cat >> $name/values.yaml <<EOF2
podAnnotations:
  prometheus.io/scrape: "true"
  prometheus.io/path: /actuator/prometheus
  prometheus.io/port: "$port"
EOF2
done
