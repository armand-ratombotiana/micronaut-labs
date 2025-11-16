#!/bin/bash

# start-all.sh - Start infrastructure services for local development
# Usage: ./scripts/start-all.sh [up|down|restart|ps]

set -e

COMMAND=${1:-up}

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo "========================================="
echo "Micronaut Mastery Labs - Infrastructure"
echo "========================================="
echo ""

case $COMMAND in
    up)
        echo "Starting infrastructure services..."
        docker-compose -f docker-compose.dev.yml up -d

        echo ""
        echo -e "${GREEN}✓ Services started successfully${NC}"
        echo ""
        echo "Available services:"
        echo "  - PostgreSQL:    localhost:5432 (user: postgres, password: postgres)"
        echo "  - Redis:         localhost:6379"
        echo "  - Kafka:         localhost:9092"
        echo "  - Zookeeper:     localhost:2181"
        echo "  - Jaeger UI:     http://localhost:16686"
        echo "  - Prometheus:    http://localhost:9090"
        echo "  - Grafana:       http://localhost:3000 (admin/admin)"
        echo ""
        echo "Use './scripts/start-all.sh ps' to check service status"
        echo "Use './scripts/start-all.sh down' to stop all services"
        ;;
    down)
        echo "Stopping infrastructure services..."
        docker-compose -f docker-compose.dev.yml down
        echo -e "${GREEN}✓ Services stopped${NC}"
        ;;
    restart)
        echo "Restarting infrastructure services..."
        docker-compose -f docker-compose.dev.yml restart
        echo -e "${GREEN}✓ Services restarted${NC}"
        ;;
    ps)
        echo "Service status:"
        docker-compose -f docker-compose.dev.yml ps
        ;;
    logs)
        docker-compose -f docker-compose.dev.yml logs -f
        ;;
    *)
        echo "Usage: $0 [up|down|restart|ps|logs]"
        exit 1
        ;;
esac
