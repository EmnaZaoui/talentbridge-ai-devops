#!/bin/bash
set -euo pipefail
REGION=eu-west-3
ACCOUNT=$(aws sts get-caller-identity --query Account --output text)

for s in discovery-service gateway-service auth-service job-service recruitment-service agent-service web; do
  repo="talentbridge/$s"
  aws ecr describe-repositories --region $REGION --repository-names "$repo" >/dev/null 2>&1 ||
    aws ecr create-repository --region $REGION --repository-name "$repo" \
      --image-tag-mutability IMMUTABLE --image-scanning-configuration scanOnPush=true >/dev/null
  aws ecr put-lifecycle-policy --region $REGION --repository-name "$repo" --lifecycle-policy-text \
    '{"rules":[{"rulePriority":1,"selection":{"tagStatus":"any","countType":"imageCountMoreThan","countNumber":5},"action":{"type":"expire"}}]}' >/dev/null
done

cat > /tmp/policy.json <<EOF
{"Version":"2012-10-17","Statement":[
 {"Effect":"Allow","Action":"ecr:GetAuthorizationToken","Resource":"*"},
 {"Effect":"Allow","Action":["ecr:BatchCheckLayerAvailability","ecr:InitiateLayerUpload",
   "ecr:UploadLayerPart","ecr:CompleteLayerUpload","ecr:PutImage","ecr:BatchGetImage",
   "ecr:GetDownloadUrlForLayer"],
  "Resource":"arn:aws:ecr:$REGION:$ACCOUNT:repository/talentbridge/*"}]}
EOF

aws iam create-user --user-name jenkins-ecr
aws iam put-user-policy --user-name jenkins-ecr --policy-name ecr-push \
  --policy-document file:///tmp/policy.json
echo "Terminé"