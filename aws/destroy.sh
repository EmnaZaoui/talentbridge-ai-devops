#!/bin/bash
set -euo pipefail
# d'abord le load balancer et les disques, puis le cluster
kubectl delete namespace talentbridge --ignore-not-found
eksctl delete cluster --name talentbridge --region us-east-1 --wait
aws ec2 describe-volumes --region us-east-1 --query 'Volumes[].[VolumeId,State]' --output table
aws elb describe-load-balancers --region us-east-1 --query 'LoadBalancerDescriptions[].LoadBalancerName'