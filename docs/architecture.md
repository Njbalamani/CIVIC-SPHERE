# Architecture

## System context

```mermaid
flowchart LR
  Citizen --> WebApp
  Officer --> WebApp
  Engineer --> WebApp
  Admin --> WebApp
  WebApp -->|REST /api/v1| API
  WebApp -->|STOMP /ws| API
  API --> Postgres[(PostgreSQL + PostGIS)]
  API --> Redis[(Redis)]
  API --> Kafka[(Kafka)]
  API --> MQTT[(Mosquitto MQTT)]
  Kafka --> API
  MQTT --> API
```

CIVIC-SPHERE is a single Spring Boot API behind a React SPA. The API owns persistence, authorization, workflow rules, analytics, audit logs, event publication and real-time notifications. The SPA renders role-specific workspaces and never makes direct database or broker connections.

## Container view

```mermaid
flowchart TB
  subgraph Browser
    SPA[React SPA]
  end
  subgraph Docker Compose
    Nginx[Nginx]
    Backend[Spring Boot API]
    PG[PostgreSQL/PostGIS]
    Redis[Redis]
    ZK[Zookeeper]
    Kafka[Kafka]
    MQTT[Mosquitto]
  end
  SPA --> Nginx
  Nginx --> Backend
  Nginx --> Backend
  Backend --> PG
  Backend --> Redis
  Backend --> Kafka
  Backend --> MQTT
```

Nginx serves the compiled SPA, proxies `/api` and upgrades `/ws` to the backend. Docker Compose starts the local stack with named volumes for PostgreSQL, Redis and uploaded attachments.

## Backend layers

| Layer | Location | Responsibility |
|---|---|---|
| Controllers | `api/controller` | HTTP routing, request validation, role checks and response shaping |
| Services | `service` | Workflow rules, authorization isolation, transactions and orchestration |
| Repositories | `repository` | Spring Data JPA access and geospatial query methods |
| Domain | `domain` | Entities, enums and persistence model |
| Security | `security` | JWT issue/validation, filters, user principal and rate limiting |
| Events | `event` | Kafka publications and consumers |
| Config | `config` | Security, WebSockets, auditing and OpenAPI |
| Migrations | `resources/db/migration` | Flyway schema and synthetic seed data |

## Service request workflow

```mermaid
sequenceDiagram
  participant C as Citizen
  participant UI as React SPA
  participant API as Spring Boot API
  participant DB as PostGIS
  participant K as Kafka
  participant W as WebSocket
  C->>UI: Submit request with category and location
  UI->>API: POST /api/v1/service-requests
  API->>DB: Persist request as SUBMITTED
  API-->>UI: Request with tracking number
  API->>K: Publish request.status event
  Officer->>API: POST /{id}/assign
  API->>DB: Persist assignment
  API->>K: Publish ASSIGNED event
  K->>API: Consume status event
  API->>W: Push notification to subscribers
  Engineer->>API: PATCH /{id}/status
  API->>DB: Persist status transition and audit log
```

## Geospatial model

Assets, incidents and service request locations use PostGIS `geometry(Point,4326)` columns. GiST indexes support nearby queries, and database triggers keep `geom` synchronized from `latitude`/`longitude`. The map UI uses Leaflet and consumes `/api/v1/gis/nearby` and `/api/v1/gis/analytics`.

## Event and telemetry flow

- IoT readings enter through `POST /api/v1/iot/telemetry`, the local simulator, or optional MQTT.
- `IoTService` validates devices, stores `DeviceTelemetry`, publishes `CIVIC-SPHERE.telemetry`, and pushes STOMP updates.
- `KafkaEventConsumer` records status and telemetry events as audit/notifications.
- `TelemetrySimulator` is enabled by `SIMULATED_TELEMETRY=true`.

## Security boundaries

- JWT bearer tokens protect REST endpoints; roles drive method-level authorization.
- Citizen queries are scoped to the authenticated citizen where applicable.
- Login attempts are rate limited through Redis-backed `RateLimitService`.
- Uploads are validated and stored outside the database under the backend upload volume.
- The default JWT secret and seed passwords are demonstration-only and must be replaced outside local use.
- Emergency dispatch remains informational; `CIVIC-SPHERE.emergency.official-dispatch=false`.

## Reliability and scaling

- Flyway migrations make schema changes repeatable.
- Kafka decouples status events from notification delivery.
- Redis supports rate limiting and can be extended to caching/session-like workloads.
- WebSocket topics can be horizontally scaled with an external message broker.
- Read-heavy GIS dashboards can be optimized with materialized views and tile caching.

## Design decisions

- Java/Spring Boot was selected for enterprise transaction handling, security and geospatial integration.
- React/TypeScript was selected for a single maintainable SPA across all municipal domains.
- PostGIS keeps location logic in the database instead of a separate geospatial service.
- All bundled domain records are synthetic so the repository is safe for demonstration.
