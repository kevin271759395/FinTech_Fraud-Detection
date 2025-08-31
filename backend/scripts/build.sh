#!/bin/bash

# Build script for Fraud Detection System
set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Configuration
IMAGE_NAME="fraud-detection"
IMAGE_TAG="${1:-latest}"
REGISTRY="${REGISTRY:-localhost:5000}"
FULL_IMAGE_NAME="${REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}"

echo -e "${GREEN}Starting build process for Fraud Detection System${NC}"

# Function to print step
print_step() {
    echo -e "${YELLOW}==> $1${NC}"
}

# Function to handle errors
handle_error() {
    echo -e "${RED}Error: $1${NC}"
    exit 1
}

# Check if required tools are installed
print_step "Checking prerequisites"
command -v mvn >/dev/null 2>&1 || handle_error "Maven is not installed"
command -v docker >/dev/null 2>&1 || handle_error "Docker is not installed"

# Clean and compile
print_step "Cleaning and compiling application"
mvn clean compile || handle_error "Maven compile failed"

# Run tests
print_step "Running tests"
mvn test || handle_error "Tests failed"

# Package application
print_step "Packaging application"
mvn package -DskipTests || handle_error "Maven package failed"

# Build Docker image
print_step "Building Docker image: ${FULL_IMAGE_NAME}"
docker build -t ${FULL_IMAGE_NAME} . || handle_error "Docker build failed"

# Tag as latest if not already
if [ "${IMAGE_TAG}" != "latest" ]; then
    docker tag ${FULL_IMAGE_NAME} ${REGISTRY}/${IMAGE_NAME}:latest
fi

# Generate build info
print_step "Generating build information"
cat > build-info.json << EOF
{
  "image": "${FULL_IMAGE_NAME}",
  "tag": "${IMAGE_TAG}",
  "buildTime": "$(date -u +%Y-%m-%dT%H:%M:%SZ)",
  "gitCommit": "$(git rev-parse --short HEAD 2>/dev/null || echo 'unknown')",
  "gitBranch": "$(git rev-parse --abbrev-ref HEAD 2>/dev/null || echo 'unknown')",
  "version": "$(mvn help:evaluate -Dexpression=project.version -q -DforceStdout)"
}
EOF

echo -e "${GREEN}Build completed successfully!${NC}"
echo -e "Image: ${FULL_IMAGE_NAME}"
echo -e "Build info saved to: build-info.json"

# Optional: Push to registry
if [ "${PUSH_IMAGE}" = "true" ]; then
    print_step "Pushing image to registry"
    docker push ${FULL_IMAGE_NAME} || handle_error "Docker push failed"
    if [ "${IMAGE_TAG}" != "latest" ]; then
        docker push ${REGISTRY}/${IMAGE_NAME}:latest || handle_error "Docker push latest failed"
    fi
    echo -e "${GREEN}Image pushed successfully!${NC}"
fi