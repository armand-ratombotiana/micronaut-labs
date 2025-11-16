# Lesson 22: Kubernetes Deployment

## Overview

Learn how to deploy Micronaut applications to Kubernetes with proper configuration, health checks, and scaling.

## Key Files

- `k8s-deployment.yml` - Deployment and Service definitions
- `k8s-configmap.yml` - Configuration management
- `k8s-secret.yml` - Secrets management
- `Dockerfile` - Container image

## Quick Start

```bash
# Build Docker image
./mvnw package -Dpackaging=docker

# Deploy to Kubernetes
kubectl apply -f k8s-deployment.yml

# Check status
kubectl get pods
kubectl get services

# View logs
kubectl logs -f deployment/micronaut-app

# Scale
kubectl scale deployment micronaut-app --replicas=5
```

## Features Covered

- Deployment configuration
- Service discovery
- Health checks (liveness/readiness)
- Resource limits
- ConfigMaps and Secrets
- Horizontal Pod Autoscaling
- Ingress configuration

## Next Steps

See Lesson 23: Service Discovery with Consul
