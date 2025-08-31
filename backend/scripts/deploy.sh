#!/bin/bash

# Deployment script for Fraud Detection System
set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Configuration
NAMESPACE="${NAMESPACE:-default}"
ENVIRONMENT="${ENVIRONMENT:-dev}"
HELM_RELEASE_NAME="${HELM_RELEASE_NAME:-fraud-detection}"
CHART_PATH="./helm/fraud-detection"
VALUES_FILE="./helm/fraud-detection/values-${ENVIRONMENT}.yaml"

echo -e "${GREEN}Starting deployment of Fraud Detection System${NC}"
echo -e "${BLUE}Environment: ${ENVIRONMENT}${NC}"
echo -e "${BLUE}Namespace: ${NAMESPACE}${NC}"

# Function to print step
print_step() {
    echo -e "${YELLOW}==> $1${NC}"
}

# Function to handle errors
handle_error() {
    echo -e "${RED}Error: $1${NC}"
    exit 1
}

# Check prerequisites
print_step "Checking prerequisites"
command -v kubectl >/dev/null 2>&1 || handle_error "kubectl is not installed"
command -v helm >/dev/null 2>&1 || handle_error "Helm is not installed"

# Check if kubectl can connect to cluster
kubectl cluster-info >/dev/null 2>&1 || handle_error "Cannot connect to Kubernetes cluster"

# Create namespace if it doesn't exist
print_step "Ensuring namespace exists"
kubectl create namespace ${NAMESPACE} --dry-run=client -o yaml | kubectl apply -f -

# Add Helm repositories
print_step "Adding Helm repositories"
helm repo add bitnami https://charts.bitnami.com/bitnami || true
helm repo update

# Check if values file exists
if [ ! -f "${VALUES_FILE}" ]; then
    echo -e "${YELLOW}Warning: Values file ${VALUES_FILE} not found, using default values${NC}"
    VALUES_FILE="./helm/fraud-detection/values.yaml"
fi

# Deploy or upgrade using Helm
print_step "Deploying application using Helm"
if helm list -n ${NAMESPACE} | grep -q ${HELM_RELEASE_NAME}; then
    echo -e "${BLUE}Upgrading existing release${NC}"
    helm upgrade ${HELM_RELEASE_NAME} ${CHART_PATH} \
        --namespace ${NAMESPACE} \
        --values ${VALUES_FILE} \
        --wait \
        --timeout 10m \
        --atomic || handle_error "Helm upgrade failed"
else
    echo -e "${BLUE}Installing new release${NC}"
    helm install ${HELM_RELEASE_NAME} ${CHART_PATH} \
        --namespace ${NAMESPACE} \
        --values ${VALUES_FILE} \
        --wait \
        --timeout 10m \
        --atomic || handle_error "Helm install failed"
fi

# Wait for deployment to be ready
print_step "Waiting for deployment to be ready"
kubectl wait --for=condition=available --timeout=300s deployment/${HELM_RELEASE_NAME} -n ${NAMESPACE} || handle_error "Deployment not ready"

# Get deployment status
print_step "Checking deployment status"
kubectl get pods -n ${NAMESPACE} -l app.kubernetes.io/name=fraud-detection
kubectl get svc -n ${NAMESPACE} -l app.kubernetes.io/name=fraud-detection

# Get ingress information
if kubectl get ingress -n ${NAMESPACE} ${HELM_RELEASE_NAME} >/dev/null 2>&1; then
    echo -e "${GREEN}Ingress information:${NC}"
    kubectl get ingress -n ${NAMESPACE} ${HELM_RELEASE_NAME}
fi

# Display access information
print_step "Access Information"
SERVICE_IP=$(kubectl get svc ${HELM_RELEASE_NAME} -n ${NAMESPACE} -o jsonpath='{.status.loadBalancer.ingress[0].ip}' 2>/dev/null || echo "")
SERVICE_PORT=$(kubectl get svc ${HELM_RELEASE_NAME} -n ${NAMESPACE} -o jsonpath='{.spec.ports[0].port}')

if [ -n "${SERVICE_IP}" ]; then
    echo -e "${GREEN}Application is accessible at: http://${SERVICE_IP}:${SERVICE_PORT}${NC}"
else
    echo -e "${GREEN}Application is accessible via port-forward:${NC}"
    echo -e "${BLUE}kubectl port-forward svc/${HELM_RELEASE_NAME} 8080:${SERVICE_PORT} -n ${NAMESPACE}${NC}"
    echo -e "${BLUE}Then access: http://localhost:8080${NC}"
fi

echo -e "${GREEN}Deployment completed successfully!${NC}"

# Optional: Run health check
if [ "${RUN_HEALTH_CHECK}" = "true" ]; then
    print_step "Running health check"
    sleep 30
    kubectl exec -n ${NAMESPACE} deployment/${HELM_RELEASE_NAME} -- curl -f http://localhost:8080/actuator/health || echo -e "${YELLOW}Health check failed, but deployment is complete${NC}"
fi