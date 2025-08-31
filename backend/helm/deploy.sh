#!/bin/bash

# Fraud Detection Helm Deployment Script

set -e

NAMESPACE=${NAMESPACE:-fraud-detection}
RELEASE_NAME=${RELEASE_NAME:-fraud-detection}
ENVIRONMENT=${ENVIRONMENT:-dev}

echo "Deploying Fraud Detection to Kubernetes..."
echo "Environment: $ENVIRONMENT"
echo "Namespace: $NAMESPACE"
echo "Release: $RELEASE_NAME"

# Create namespace if it doesn't exist
kubectl create namespace $NAMESPACE --dry-run=client -o yaml | kubectl apply -f -

# Deploy based on environment
case $ENVIRONMENT in
  "prod"|"production")
    echo "Deploying to production environment..."
    helm upgrade --install $RELEASE_NAME ./fraud-detection \
      --namespace $NAMESPACE \
      --values ./fraud-detection/values.yaml \
      --values ./fraud-detection/values-prod.yaml \
      --set-string image.tag=${IMAGE_TAG:-latest} \
      --wait --timeout=10m
    ;;
  "dev"|"development")
    echo "Deploying to development environment..."
    helm upgrade --install $RELEASE_NAME ./fraud-detection \
      --namespace $NAMESPACE \
      --values ./fraud-detection/values.yaml \
      --set-string image.tag=${IMAGE_TAG:-latest} \
      --wait --timeout=10m
    ;;
  *)
    echo "Unknown environment: $ENVIRONMENT"
    echo "Supported environments: dev, prod"
    exit 1
    ;;
esac

echo "Deployment completed successfully!"
echo "Check status with: kubectl get pods -n $NAMESPACE"