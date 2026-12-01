# Deployment Guide

## Deployment shape

For a non-local environment, deploy the backend and frontend as separate services behind TLS. Use managed PostgreSQL with PostGIS, managed Redis and managed Kafka where available. Keep Mosquitto only for simulated device demonstrations.

## Required configuration

Set environment variables rather than editing `application.yml`:

| Variable | Purpose |
|---|---|
| `DB_URL` | PostgreSQL JDBC URL |
| `DB_USER` | Database user |
| `DB_PASSWORD` | Database password from a secret store |
| `JWT_SECRET` | Long random signing secret from a secret store |
| `JWT_EXPIRATION_MS` | Token lifetime |
| `REDIS_HOST` / `REDIS_PORT` | Redis endpoint |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka brokers |
| `FLYWAY_ENABLED` | Enables schema migrations |
| `SIMULATED_TELEMETRY` | Keep `true` for demos; set only with a controlled feed |
| `MQTT_ENABLED` | Enable MQTT ingestion |
| `MQTT_BROKER` | Simulated broker URL |
| `VITE_API_URL` | Public API base path for the SPA build |

Never use the checked-in default `JWT_SECRET` or default database password outside local demonstration.

## Build

```powershell
cd D:\Civic-Sphere\backend
mvn -q -DskipTests package
```

```powershell
cd D:\Civic-Sphere\frontend
npm ci
npm run build
```

Container images:

```powershell
docker build -f infrastructure/docker/Dockerfile.backend -t CIVIC-SPHERE-backend:1.0.0 backend
docker build -f infrastructure/docker/Dockerfile.frontend -t CIVIC-SPHERE-frontend:1.0.0 frontend
```

## Reverse proxy

Use the Nginx configuration in `infrastructure/docker/nginx.conf` as a starting point. Production proxy requirements:

- Terminate TLS at the proxy or ingress.
- Proxy `/api` to the backend.
- Upgrade `/ws` for STOMP/WebSocket.
- Set conservative request body limits for uploads.
- Add security headers and appropriate CORS policy.
- Serve SPA routes through `try_files ... /index.html`.

## Database operations

- Run Flyway as a controlled deployment step and review migrations before release.
- Back up PostgreSQL before migrations.
- Verify the PostGIS extension exists.
- Monitor migration checksums; do not edit applied migration files.
- Use point-in-time recovery and test restores.

## Observability

- Health endpoint: `/actuator/health`.
- OpenAPI: `/swagger-ui.html` if exposed intentionally.
- Log level: `com.CIVIC-SPHERE: INFO` by default.
- Audit records are written through `AuditService` and stored in `audit_logs`.
- Kafka topics: `CIVIC-SPHERE.request.status` and `CIVIC-SPHERE.telemetry`.

## Security checklist

- Replace all demo users and synthetic identities.
- Rotate JWT secrets and database credentials.
- Disable Swagger UI in public production unless required.
- Enforce HTTPS-only cookies/tokens transport.
- Review RBAC rules and remove demo accounts.
- Keep `CIVIC-SPHERE.emergency.official-dispatch=false`.
- Validate attachment size/type limits and scan uploads if real files are introduced.
- Do not connect real emergency or utility systems without separate compliance work.

## Scaling notes

- Run multiple backend replicas behind the proxy using a shared Redis and Kafka cluster.
- Use sticky WebSocket sessions or an external broker for multi-replica STOMP fan-out.
- Add read replicas for GIS/reporting workloads.
- Cache expensive analytics and materialize spatial aggregates when data volume grows.
- Partition telemetry tables by time if retention becomes large.

## Rollback

- Roll back application images first.
- Do not automatically reverse Flyway migrations; restore the database from backup when schema changes must be undone.
- Keep previous frontend assets available for fast SPA rollback.
