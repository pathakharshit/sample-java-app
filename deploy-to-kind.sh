#!/bin/bash

# Ensure script halts on error
set -e

echo "1. Building sample-java-app with Maven..."
mvn clean package -DskipTests

echo "2. Building Docker image..."
docker build -t sample-java-app:latest .

echo "3. Loading Docker image into Kind cluster..."
# Replace 'kind' with your cluster name if different
kind load docker-image sample-java-app:latest --name kind || kind load docker-image sample-java-app:latest

echo "4. Deploying to Kubernetes..."
kubectl apply -f k8s-manifest.yaml

echo "5. Waiting for pods to be ready..."
kubectl rollout status deployment/mongo --timeout=60s
kubectl rollout status deployment/sample-java-app --timeout=60s

echo "========================================="
echo "Deployment successful!"
echo "MongoDB 4.4 is running."
echo "Sample Java App is running."
echo ""
echo "To test the APIs, run:"
echo "kubectl port-forward svc/sample-java-app 8080:8080 &"
echo "chmod +x test-apis.sh"
echo "./test-apis.sh"
echo "========================================="
