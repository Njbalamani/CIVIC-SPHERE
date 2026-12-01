# CIVIC-SPHERE

![Java](https://img.shields.io/badge/Java-21%2B-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-6DB33F?logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=0b1f2a)
![TypeScript](https://img.shields.io/badge/TypeScript-5-3178C6?logo=typescript&logoColor=white)
![PostGIS](https://img.shields.io/badge/PostgreSQL-PostGIS-336791?logo=postgresql&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-0ea5a4)

CIVIC-SPHERE is an enterprise smart city infrastructure and municipal operations platform. It unifies citizen service requests, geospatial asset management, water and waste operations, IoT telemetry, emergency incident coordination, finance/contracts, analytics, audit logging, and role-based administration in one secure platform.

> **Data & safety notice:** All bundled records are synthetic. CIVIC-SPHERE does not connect to real government systems, does not dispatch real emergency services, and simulates IoT telemetry by default.

## Table of Contents

- [Key Capabilities](#key-capabilities)
- [Architecture](#architecture)
- [Workflow Diagrams](#workflow-diagrams)
- [Technology Stack](#technology-stack)
- [Installation Requirements](#installation-requirements)
- [Quick Start (Docker)](#quick-start-docker)
- [Local Development Setup](#local-development-setup)
- [Configuration](#configuration)
- [Verification & Testing](#verification--testing)
- [API & Documentation](#api--documentation)
- [Project Structure](#project-structure)
- [Security & Deployment Notes](#security--deployment-notes)
- [License](#license)

## Key Capabilities

- **Citizen services:** registration, profile, service request submission, tracking, attachments, feedback, notifications.
- **Municipal operations:** role-based workflows for request registration, assignment, investigation, resolution, and closure.
- **Geospatial intelligence:** PostGIS-backed assets/requests/incidents with nearby queries and GIS analytics.
- **Infrastructure domains:** roads, inspections, maintenance, waste, water, streetlights, IoT devices.
- **Emergency coordination:** simulated incident management, response teams, timelines (no official dispatch).
- **Analytics & governance:** dashboards, exports, audit logs, RBAC, JWT security, rate limiting.
- **Event-driven updates:** Kafka events, Redis support, WebSocket/STOMP real-time notifications.

## Architecture

```mermaid
flowchart LR
  subgraph Users
    C[Citizen]
    O[Officer/Admin/Engineer]
  end
  subgraph Frontend
    SPA[React + TypeScript SPA]
  end
  subgraph Backend
    API[Spring Boot REST API]
    SEC[JWT + RBAC + Rate Limit]
    EVT[Kafka Producer/Consumer]
    WS[WebSocket/STOMP]
  end
  subgraph Data
    PG[(PostgreSQL + PostGIS)]
    R[(Redis)]
    K[(Kafka)]
    M[(Mosquitto MQTT - simulated)]
  end

  C --> SPA
  O --> SPA
  SPA -->|REST /api/v1| API
  SPA -->|/ws| WS
  API --> SEC
  API --> PG
  API --> R
  API --> EVT
  EVT <--> K
  API --> M
  API --> WS
```

## Workflow Diagrams

### Service Request Lifecycle

```mermaid
flowchart TD
  A[Citizen submits request] --> B[SUBMITTED]
  B --> C[REGISTERED]
  C --> D[ASSIGNED]
  D --> E[UNDER_INVESTIGATION]
  E --> F[IN_PROGRESS]
  F --> G[RESOLVED]
  G --> H[CLOSED]
  B --> R[REJECTED]
  C --> R
  D --> R
  E --> R
```

### Telemetry & Event Flow

```mermaid
sequenceDiagram
  participant D as Simulated Device/MQTT
  participant API as Spring Boot API
  participant DB as PostGIS
  participant K as Kafka
  participant WS as WebSocket Clients

  D->>API: Telemetry payload
  API->>DB: Store device telemetry
  API->>K: Publish civicsphere.telemetry
  K->>API: Consumer processes event
  API->>WS: Push real-time update
```

## Technology Stack

| Layer | Technologies |
|---|---|
| Backend | Java 21 target, Spring Boot 3.4.1, Spring Security, Spring Data JPA, Validation, WebSocket, Flyway, JWT (JJWT), Springdoc OpenAPI |
| Frontend | React 18, TypeScript, Vite, Axios, React Router, Leaflet, Chart.js, Lucide React |
| Data & Messaging | PostgreSQL 16 + PostGIS, Redis 7, Kafka, Mosquitto MQTT |
| DevOps | Docker, Docker Compose, Nginx |
| Testing | JUnit 5, Mockito, AssertJ, Spring Test, Testcontainers (optional) |

## Installation Requirements

- **Docker Desktop / Docker Engine** with Docker Compose v2 (recommended path)
- **Java 21+** (project targets Java 21; Java 26 supported with included test config)
- **Maven 3.9+** or use included wrapper where available
- **Node.js 20+** and **npm 10+**
- **Git**
- ~5 GB free disk space for images/dependencies/volumes

## Quick Start (Docker)

```powershell
git clone https://github.com/Njbalamani/CIVIC-SPHERE.git
cd CIVIC-SPHERE
Copy-Item .env.example .env
# Edit .env: set DB_PASSWORD and JWT_SECRET

cd infrastructure
docker compose --env-file ..\.env up --build
```

Open:

- Frontend: `http://localhost:3000`
- Backend API: `http://localhost:8080`
- Health: `http://localhost:8080/actuator/health`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

## Local Development Setup

### 1. Clone repository

```powershell
git clone https://github.com/Njbalamani/CIVIC-SPHERE.git
cd CIVIC-SPHERE
Copy-Item .env.example .env
```

### 2. Start dependencies

Run PostgreSQL/PostGIS, Redis, Kafka, and optionally Mosquitto (Docker Compose can be used for infra services only).

### 3. Run backend

```powershell
cd backend
mvn spring-boot:run
```

If Maven is not on PATH, use your Maven executable path or `.\mvnw.cmd` where applicable.

### 4. Run frontend

```powershell
cd frontend
npm install
npm run dev
```

Frontend dev server: `http://localhost:5173` (proxies `/api` to `http://localhost:8080`).

## Configuration

Key environment variables (`.env.example`):

| Variable | Description | Default/Example |
|---|---|---|
| `DB_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/civicsphere` |
| `DB_USER` / `DB_PASSWORD` | Database credentials | `civicsphere` / `change-me` |
| `JWT_SECRET` | JWT signing secret | replace with long random secret |
| `REDIS_HOST` / `REDIS_PORT` | Redis connection | `localhost` / `6379` |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka brokers | `localhost:9092` |
| `SIMULATED_TELEMETRY` | Enable simulated telemetry | `true` |
| `MQTT_ENABLED` | Enable MQTT ingestion | `false` |
| `VITE_API_URL` | Frontend API base path | `/api/v1` |

## Verification & Testing

### Automated verification

```powershell
powershell -File .\scripts\verify.ps1
```

### Backend tests

```powershell
cd backend
mvn test
```

Optional PostGIS/Testcontainers integration test (requires Docker daemon):

```powershell
mvn -Dcivicsphere.integration=true test
```

### Frontend checks

```powershell
cd frontend
npm run lint
npm run build
```

## API & Documentation

- `docs/architecture.md` - system architecture and data flows
- `docs/er-diagram.md` - entity relationship diagram
- `docs/api.md` - REST API reference
- `docs/gis-integration.md` - PostGIS/map integration
- `docs/installation.md` - installation guide
- `docs/deployment-guide.md` - deployment guidance
- `docs/user-manual.md` - role-based user manual
- `docs/testing.md` - testing guide
- `docs/synthetic-data.md` - synthetic data/simulation boundaries

## Project Structure

```text
CIVIC-SPHERE/
  backend/                 Spring Boot API, Flyway migrations, tests
  frontend/                React + TypeScript SPA
  infrastructure/          Docker Compose, Dockerfiles, Nginx, Mosquitto config
  docs/                    Architecture, API, GIS, deployment, testing docs
  scripts/                 Verification scripts
  .env.example             Environment template
  LICENSE                  MIT License
  README.md                Project documentation
```

## Security & Deployment Notes

- Replace default `JWT_SECRET`, DB passwords, and demo credentials before any non-local deployment.
- Keep `civicsphere.emergency.official-dispatch=false`; platform is for simulated coordination only.
- Keep telemetry simulated unless connected to controlled, approved test sources.
- Review RBAC, TLS, secrets management, logging, backups, and monitoring before production use.
- Do not push or publish sensitive configuration.

## License

This project is licensed under the [MIT License](./LICENSE).

Copyright (c) 2026 N J Bala Manikantan.