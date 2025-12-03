# Copilot Docker Instructions for Orbis Demo Project

## Docker Environment Overview
This project uses Docker Compose to manage containerized services.

## Services

### Home Assistant
- **Image**: `ghcr.io/home-assistant/home-assistant:stable`
- **Container Name**: `homeassistant`
- **Port**: `8123` (Web UI accessible at `http://localhost:8123`)
- **Timezone**: `Europe/Amsterdam`
- **Config Directory**: `./homeassistant-config` mounted to `/config`

## Common Docker Commands

### Starting Services
```bash
# Start all services in detached mode
docker compose up -d

# Start with logs visible
docker compose up

# Start a specific service
docker compose up -d homeassistant
```

### Stopping Services
```bash
# Stop all services
docker compose down

# Stop and remove volumes
docker compose down -v

# Stop a specific service
docker compose stop homeassistant
```

### Viewing Logs
```bash
# View logs for all services
docker compose logs

# Follow logs in real-time
docker compose logs -f

# View logs for specific service
docker compose logs homeassistant

# View last N lines
docker compose logs --tail=100 homeassistant
```

### Container Management
```bash
# List running containers
docker compose ps

# Restart a service
docker compose restart homeassistant

# Execute command in running container
docker compose exec homeassistant bash

# Pull latest images
docker compose pull
```

## Development Workflow

### Running the Full Stack
1. Start Docker services: `docker compose up -d`
2. Start Spring Boot app: `./mvnw spring-boot:run`

### Rebuilding After Changes
```bash
# Rebuild and restart services
docker compose up -d --build

# Force recreate containers
docker compose up -d --force-recreate
```

## Configuration Files

### Docker Compose
- **File**: `docker-compose.yml`
- **Location**: Project root

### Home Assistant Configuration
- **Directory**: `homeassistant-config/`
- **Main Config**: `homeassistant-config/configuration.yaml`
- **Automations**: `homeassistant-config/automations.yaml`
- **Secrets**: `homeassistant-config/secrets.yaml` (not committed to version control)

## Troubleshooting

### Container Won't Start
```bash
# Check container logs
docker compose logs homeassistant

# Check container status
docker compose ps -a

# Inspect container
docker inspect homeassistant
```

### Port Conflicts
If port 8123 is in use:
1. Stop conflicting service, or
2. Modify `docker-compose.yml` to use a different host port (e.g., `"8124:8123"`)

### Permission Issues
The Home Assistant container runs in privileged mode. If you encounter permission issues with mounted volumes:
```bash
# Check ownership of config directory
ls -la homeassistant-config/

# Fix permissions if needed (macOS/Linux)
sudo chown -R $(whoami) homeassistant-config/
```

### Resetting Home Assistant
```bash
# Stop and remove container with volumes
docker compose down -v

# Remove config (careful - this deletes your configuration!)
rm -rf homeassistant-config/*

# Start fresh
docker compose up -d
```

## Best Practices

1. **Always use `docker compose`** (not `docker-compose`) for modern Docker installations
2. **Check logs first** when debugging container issues
3. **Use `.env` files** for environment-specific variables
4. **Don't commit secrets** - use `secrets.yaml` which should be in `.gitignore`
5. **Pull images regularly** to get security updates: `docker compose pull`

## Adding New Services

When adding new services to `docker-compose.yml`:
1. Define the service with appropriate image/build context
2. Configure volumes for persistent data
3. Set up networks if services need to communicate
4. Expose ports only when necessary
5. Use environment variables for configuration

### Example: Adding a Database
```yaml
services:
  postgres:
    image: postgres:16
    container_name: demo-postgres
    environment:
      POSTGRES_DB: demo
      POSTGRES_USER: demo
      POSTGRES_PASSWORD: ${POSTGRES_PASSWORD}
    volumes:
      - postgres-data:/var/lib/postgresql/data
    ports:
      - "5432:5432"

volumes:
  postgres-data:
```
