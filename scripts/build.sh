#!/bin/bash

# Build script for Task Manager application

set -e

echo "Building Task Manager application..."

# Check if Maven is installed
if ! command -v mvn &> /dev/null, then
    echo "Maven is not installed. Please install Maven first."
    exit 1
fi

# Clean and package the application
mvn clean package -DskipTests

# Build Docker image
docker build -t task-manager:latest .

echo "Build completed successfully!"