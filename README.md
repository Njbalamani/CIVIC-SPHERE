# CIVIC-SPHERE

![Java](https://img.shields.io/badge/Java-21%2B-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-6DB33F?logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=0b1f2a)
![TypeScript](https://img.shields.io/badge/TypeScript-5-3178C6?logo=typescript&logoColor=white)
![PostGIS](https://img.shields.io/badge/PostgreSQL-PostGIS-336791?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-0ea5a4)

**CIVIC-SPHERE** is an enterprise smart city infrastructure and municipal operations platform. It unifies citizen service requests, geospatial asset management, water and waste operations, IoT telemetry, emergency incident coordination, finance/contracts, analytics, audit logging, and role-based administration in one secure system.

> **Data & safety notice:** All bundled records are synthetic. CIVIC-SPHERE does not connect to real government systems, does not dispatch real emergency services, and simulates IoT telemetry by default.

---

## Table of Contents

- [Key Capabilities](#key-capabilities)
- [System Architecture](#system-architecture)
- [Workflow Diagrams](#workflow-diagrams)
- [Technology Stack](#technology-stack)
- [Installation Requirements](#installation-requirements)
- [Installation & Deployment](#installation--deployment)
- [Configuration](#configuration)
- [Verification & Testing](#verification--testing)
- [API & Documentation](#api--documentation)
- [Project Structure](#project-structure)
- [Security & Deployment Notes](#security--deployment-notes)
- [License](#license)

---

## Key Capabilities

| Domain | Capabilities |
|---|---|
| **Citizen Services** | Registration, profile management, service request submission, tracking, attachments, feedback, notifications |
| **Municipal Operations** | Role-based workflows for registration, assignment, investigation, resolution, and closure |
| **Geospatial Intelligence** | PostGIS-backed assets/requests/incidents, nearby queries, GIS analytics, map visualization |
| **Infrastructure** | Roads, inspections, maintenance, waste, water, streetlights, IoT device management |
| **Emergency Coordination** | Simulated incident management, response teams, timelines *(no official dispatch)* |
| **Analytics & Governance** | Dashboards, exports, audit logs, RBAC, JWT security, rate limiting |
| **Real-time Events** | Kafka events, Redis support, WebSocket/STOMP notifications, simulated MQTT telemetry |

---

## System Architecture

```mermaid
flowchart LR
  subgraph Users
    C[Citizen]
    O[Officer / Admin / Engineer]
  end

  subgraph Frontend
    SPA[React + TypeScript SPA\nNginx]
  end

  subgraph Backend
    API[Spring Boot REST API]
    SEC[JWT + RBAC + Rate Limit]
    EVT[Kafka Producer / Consumer]
    WS[WebSocket / STOMP]
  end

  subgraph Data & Messaging
    PG[(PostgreSQL + PostGIS)]
    R[(Redis)]
    K[(Kafka)]
    M[(Mosquitto MQTT\nSimulated)]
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

### Container / Deployment View

```mermaid
flowchart TB
  subgraph Browser
    UI[React SPA]
  end

  subgraph Docker Compose Stack
    N[Nginx :3000]
    B[Spring Boot API :8080]
    P[(PostgreSQL/PostGIS :5432)]
    RD[(Redis :6379)]
    Z[Zookeeper :2181]
    KF[Kafka :9092]
    MQ[Mosquitto :1883]
  end

  UI --> N
  N -->|/api, /ws| B
  B --> P
  B --> RD
  B --> KF
  B --> MQ
  KF --- Z
```

---

## Workflow Diagrams

### Service Request Lifecycle

```mermaid
flowchart TD
  A[Citizen submits service request] --> B[SUBMITTED]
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

  style A fill:#0ea5a4,color:#fff
  style H fill:#22c55e,color:#fff
  style R fill:#ef4444,color:#fff
```

### Telemetry & Real-time Event Flow

```mermaid
sequenceDiagram
  participant D as Simulated Device / MQTT
  participant API as Spring Boot API
  participant DB as PostgreSQL/PostGIS
  participant K as Kafka
  participant WS as WebSocket Clients

  D->>API: Telemetry payload
  API->>DB: Store device telemetry
  API->>K: Publish civicsphere.telemetry
  K->>API: Consumer processes event
  API->>WS: Push real-time update to subscribers
```

### Entity Relationship (High-Level)

```mermaid
erDiagram
  USER ||--o{ MUNICIPAL_SERVICE_REQUEST : submits
  CITIZEN ||--|| USER : has_account
  CITIZEN ||--o{ MUNICIPAL_SERVICE_REQUEST : files
  DEPARTMENT ||--o{ USER : employs
  REQUEST_CATEGORY ||--o{ MUNICIPAL_SERVICE_REQUEST : classifies
  MUNICIPAL_SERVICE_REQUEST ||--o{ REQUEST_ASSIGNMENT : assigned
  MUNICIPAL_SERVICE_REQUEST ||--o{ REQUEST_FEEDBACK : receives
  INFRASTRUCTURE_ASSET ||--o{ MAINTENANCE_TASK : scheduled
  IOT_DEVICE ||--o{ DEVICE_TELEMETRY : emits
  EMERGENCY_INCIDENT ||--o{ INCIDENT_TIMELINE : tracks
  CONTRACTOR ||--o{ CONTRACT : awarded
  MUNICIPAL_PROJECT ||--o{ CONTRACT : governed_by
```

> Detailed ER diagram: [`docs/er-diagram.md`](./docs/er-diagram.md)

---

## Technology Stack

| Layer | Technologies |
|---|---|
| **Backend** | Java 21, Spring Boot 3.4.1, Spring Security, Spring Data JPA, Validation, WebSocket, Flyway, JJWT, Springdoc OpenAPI |
| **Frontend** | React 18, TypeScript, Vite, Axios, React Router, Leaflet, Chart.js, Lucide React |
| **Data & Messaging** | PostgreSQL 16 + PostGIS, Redis 7, Apache Kafka, Eclipse Mosquitto MQTT |
| **DevOps** | Docker, Docker Compose, Nginx |
| **Testing** | JUnit 5, Mockito, AssertJ, Spring Test, Testcontainers (optional) |

---

## Installation Requirements

### Prerequisites

- **Git** - source control
- **Docker Desktop / Docker Engine** with **Docker Compose v2** *(recommended for deployment)*
- **Java 21+** - local backend development
- **Maven 3.9+** - backend build (or use included wrapper where available)
- **Node.js 20+** and **npm 10+** - local frontend development
- **~5 GB** free disk space for images, dependencies, and volumes

### Verify Installed Tools

```powershell
git --version
docker --version
docker compose version
java --version
mvn -version
node --version
npm --version
```

---

## Installation & Deployment

### 1. Clone the Repository

```powershell
git clone https://github.com/Njbalamani/CIVIC-SPHERE.git
cd CIVIC-SPHERE
```

### 2. Configure Environment

```powershell
Copy-Item .env.example .env
```

Edit `.env` and replace at minimum:

- `DB_PASSWORD` - strong database password
- `JWT_SECRET` - long random secret

### 3. Deploy with Docker Compose (Recommended)

```powershell
cd infrastructure
docker compose --env-file ..\.env up --build -d
```

Check service status:

```powershell
docker compose ps
```

View logs:

```powershell
docker compose logs -f
```

Stop deployment:

```powershell
docker compose down
```

Remove deployment and local volumes:

```powershell
docker compose down -v
```

### 4. Access the Application

| Service | URL |
|---|---|
| Frontend | `http://localhost:3000` |
| Backend API | `http://localhost:8080` |
| Health Check | `http://localhost:8080/actuator/health` |
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| PostgreSQL | `localhost:5432` |
| Redis | `localhost:6379` |
| Kafka | `localhost:9092` |
| MQTT | `localhost:1883` |

---

## Local Development Setup

### Start Infrastructure Dependencies

Use Docker Compose for infra services, or run PostgreSQL/PostGIS, Redis, Kafka, and Mosquitto locally.

### Backend

```powershell
cd backend
mvn spring-boot:run
```

If Maven is not on PATH, use your Maven executable path or `.\mvnw.cmd` where applicable.

### Frontend

```powershell
cd frontend
npm install
npm run dev
```

Frontend dev server: `http://localhost:5173` (proxies `/api` to `http://localhost:8080`).

If PowerShell blocks `npm.ps1`, run:

```powershell
cmd /c "npm install"
cmd /c "npm run dev"
```

---

## Configuration

Key environment variables (`.env.example`):

| Variable | Description | Default / Example |
|---|---|---|
| `DB_NAME` | PostgreSQL database name | `civicsphere` |
| `DB_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/civicsphere` |
| `DB_USER` | Database user | `civicsphere` |
| `DB_PASSWORD` | Database password | `change-me` |
| `JWT_SECRET` | JWT signing secret | replace with long random secret |
| `JWT_EXPIRATION_MS` | JWT expiration | `86400000` |
| `REDIS_HOST` / `REDIS_PORT` | Redis connection | `localhost` / `6379` |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka brokers | `localhost:9092` |
| `SIMULATED_TELEMETRY` | Enable simulated telemetry | `true` |
| `MQTT_ENABLED` | Enable MQTT ingestion | `false` |
| `MQTT_BROKER` | MQTT broker URL | `tcp://localhost:1883` |
| `SERVER_PORT` | Backend port | `8080` |
| `VITE_API_URL` | Frontend API base path | `/api/v1` |

---

## Verification & Testing

### Automated Verification Script

```powershell
powershell -File .\scripts\verify.ps1
```

### Backend Tests

```powershell
cd backend
mvn test
```

Optional PostGIS/Testcontainers integration test (requires Docker daemon):

```powershell
mvn -Dcivicsphere.integration=true test
```

### Frontend Checks

```powershell
cd frontend
npm run lint
npm run build
```

---

## API & Documentation

| Document | Description |
|---|---|
| [`docs/architecture.md`](./docs/architecture.md) | System architecture and data flows |
| [`docs/er-diagram.md`](./docs/er-diagram.md) | Entity relationship diagram |
| [`docs/api.md`](./docs/api.md) | REST API reference |
| [`docs/gis-integration.md`](./docs/gis-integration.md) | PostGIS and map integration |
| [`docs/installation.md`](./docs/installation.md) | Installation guide |
| [`docs/deployment-guide.md`](./docs/deployment-guide.md) | Deployment guidance |
| [`docs/user-manual.md`](./docs/user-manual.md) | Role-based user manual |
| [`docs/testing.md`](./docs/testing.md) | Testing guide |
| [`docs/synthetic-data.md`](./docs/synthetic-data.md) | Synthetic data and simulation boundaries |

---

## Project Structure

```text
CIVIC-SPHERE/
├── backend/                 # Spring Boot API, Flyway migrations, tests
├── frontend/                # React + TypeScript SPA
├── infrastructure/          # Docker Compose, Dockerfiles, Nginx, Mosquitto config
├── docs/                    # Architecture, API, GIS, deployment, testing docs
├── scripts/                 # Verification scripts
├── .env.example             # Environment template
├── .gitignore
├── LICENSE                  # MIT License
└── README.md                # Project documentation
```

---

## Security & Deployment Notes

- Replace default `JWT_SECRET`, database passwords, and demo credentials before any non-local deployment.
- Keep `civicsphere.emergency.official-dispatch=false`; platform is for simulated coordination only.
- Keep telemetry simulated unless connected to controlled, approved test sources.
- Review RBAC, TLS, secrets management, logging, backups, and monitoring before production use.
- Never commit `.env` or sensitive secrets.

---

## License

This project is licensed under the [MIT License](./LICENSE).

**Copyright (c) 2026 N J Bala Manikantan**. All rights reserved under the terms of the MIT License.