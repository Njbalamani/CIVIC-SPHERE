# Installation

## Prerequisites

- Windows, macOS or Linux with Docker Desktop/Engine and Docker Compose v2.
- Java 21+ for local backend development. Java 26 works with the current Lombok and Surefire settings.
- Node.js 20+ and npm for local frontend development.
- Maven 3.9+ or the provided wrapper. In the current environment, `D:\InsureTechX\.tools\apache-maven-3.9.9\bin\mvn.cmd` is available even though `mvn` is not on PATH.
- At least 5 GB free disk space for images, dependencies and data volumes.

## Docker Compose installation

```powershell
cd D:\Civic-Sphere
Copy-Item .env.example .env
```

Edit `.env` and replace at least `DB_PASSWORD` and `JWT_SECRET`.

```powershell
cd D:\Civic-Sphere\infrastructure
docker compose --env-file ..\.env up --build
```

Services:

| Service | URL |
|---|---|
| Frontend | `http://localhost:3000` |
| Backend | `http://localhost:8080` |
| Health | `http://localhost:8080/actuator/health` |
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| PostgreSQL | `localhost:5432` |
| Redis | `localhost:6379` |
| Kafka | `localhost:9092` |
| MQTT | `localhost:1883` |

Stop the stack:

```powershell
docker compose down
```

Remove local data volumes:

```powershell
docker compose down -v
```

## Local backend

Start PostgreSQL/PostGIS, Redis and Kafka first, then:

```powershell
cd D:\Civic-Sphere\backend
mvn clean spring-boot:run
```

If Maven is not on PATH:

```powershell
& 'D:\InsureTechX\.tools\apache-maven-3.9.9\bin\mvn.cmd' clean spring-boot:run
```

The application runs Flyway migrations on startup. Default database settings are `jdbc:postgresql://localhost:5432/CIVIC-SPHERE`, user `CIVIC-SPHERE`, password `CIVIC-SPHERE`.

## Local frontend

```powershell
cd D:\Civic-Sphere\frontend
npm install
npm run dev
```

Open `http://localhost:5173`. The Vite proxy forwards `/api` to the backend.

If PowerShell blocks `npm.ps1`, run npm through `cmd`:

```powershell
cmd /c "npm install"
cmd /c "npm run dev"
```

## Demo login

Use password `password`. Start with:

- `superadmin`
- `cityadmin`
- `officer`
- `engineer`
- `citizen`

## Verification

```powershell
powershell -File D:\Civic-Sphere\scripts\verify.ps1
```

Optional geospatial integration test:

```powershell
& 'D:\InsureTechX\.tools\apache-maven-3.9.9\bin\mvn.cmd' -DCIVIC-SPHERE.integration=true test
```

This requires a running Docker daemon and downloads `postgis/postgis:16-3.4`.
