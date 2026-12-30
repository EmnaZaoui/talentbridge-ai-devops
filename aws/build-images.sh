#!/bin/bash
set -euo pipefail
REGION=us-east-1
ACCOUNT=$(aws sts get-caller-identity --query Account --output text)
REGISTRY=$ACCOUNT.dkr.ecr.$REGION.amazonaws.com
cd "$(dirname "$0")/.."
TAG=$(git rev-parse --short=8 HEAD)

aws ecr get-login-password --region $REGION | docker login -u AWS --password-stdin $REGISTRY

for s in discovery-service gateway-service auth-service job-service recruitment-service agent-service web; do
  repo=talentbridge/$s
  aws ecr describe-repositories --region $REGION --repository-names $repo >/dev/null 2>&1 ||
    aws ecr create-repository --region $REGION --repository-name $repo >/dev/null
  if aws ecr describe-images --region $REGION --repository-name $repo --image-ids imageTag=$TAG >/dev/null 2>&1; then
    echo "$s déjà publié"; continue
  fi
  if [ "$s" = web ]; then
    DOCKER_BUILDKIT=1 docker build -t $REGISTRY/$repo:$TAG talentbridge-web
  else
    DOCKER_BUILDKIT=1 docker build -t $REGISTRY/$repo:$TAG -f $s/Dockerfile .
  fi
  docker push $REGISTRY/$repo:$TAG
done
echo "TAG = $TAG"