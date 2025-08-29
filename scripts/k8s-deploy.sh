#!/bin/bash

# Kubernetes deployment script for Task Manager application

set -e

echo "Deploying Task Manager to Kubernetes..."

# Check if kubectl is installed
if ! command -v kubectl &> /dev/null, then
    echo "kubectl is not installed. Please install kubectl first."
    exit 1
fi

# Create namespace if it doesn't exist
kubectl create namespace task-manager || true

# Apply configuration
kubectl apply -f k8s/configmap.yaml -n task-manager
kubectl apply -f k8s/secret.yaml -n task-manager
kubectl apply -f k8s/deployment.yaml -n task-manager
kubectl apply -f k8s/service.yaml -n task-manager

# Wait for deployment to complete
echo "Waiting for deployment to complete..."
kubectl rollout status deployment/task-manager -n task-manager

echo "Kubernetes deployment completed successfully!"
echo "To access the application, set up port forwarding:"
echo "kubectl port-forward svc/task-manager-service 8080:8080 -n task-manager"
echo "Then visit: http://localhost:8080"