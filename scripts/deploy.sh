#!/bin/bash

# Deployment script for Task Manager application

set -e

echo "Deploying Task Manager application..."

# Check if Docker Compose is installed
if ! command -v docker-compose &> /dev/null, then
    echo "Docker Compose is not installed. Please install Docker Compose first."
    exit 1
fi

# Stop and remove existing containers
docker-compose down || true

# Build and start containers
docker-compose up -d --build

echo "Deployment completed successfully!"
echo "Application is running at: http://localhost:8080"
echo "API documentation: http://localhost:8080/swagger-ui.html"