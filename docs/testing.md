# Testing

## Backend tests

Run the full unit suite:

```powershell
cd D:\Civic-Sphere\backend
& 'D:\InsureTechX\.tools\apache-maven-3.9.9\bin\mvn.cmd' test
```

Current tests cover:

- `AuthServiceTest` - citizen registration and account creation.
- `ServiceRequestServiceTest` - request submission, transitions and citizen ownership isolation.
- `IoTServiceTest` - telemetry ingestion and validation.
- `EmergencyServiceTest` - incident registration, timeline and team assignment.
- `AnalyticsServiceTest` - analytics aggregation calculations.

The Surefire configuration enables experimental Byte Buddy support and dynamic agent loading because the local JDK is Java 26 while the Spring Boot-managed Byte Buddy baseline targets older Java releases.

## Geospatial integration test

`PostGisIntegrationTest` is guarded by the system property `CIVIC-SPHERE.integration`, so normal unit runs skip it. It requires Docker and downloads `postgis/postgis:16-3.4`.

```powershell
& 'D:\InsureTechX\.tools\apache-maven-3.9.9\bin\mvn.cmd' -DCIVIC-SPHERE.integration=true test
```

It verifies PostGIS extension support and meter-based nearby queries using `ST_DWithin` and `ST_Distance`.

## Frontend checks

```powershell
cd D:\Civic-Sphere\frontend
cmd /c "npm run lint"
cmd /c "npm run build"
```

`npm run build` includes TypeScript compilation through `tsc -b`. A Vite chunk-size warning is expected because the SPA contains all municipal modules in one main bundle.

## Full verification

```powershell
powershell -File D:\Civic-Sphere\scripts\verify.ps1
```

The verification script runs backend tests, frontend lint and frontend production build from the repository root.

## Runtime smoke checks

With Docker Compose running:

```powershell
curl http://localhost:8080/actuator/health
curl http://localhost:8080/swagger-ui.html
curl http://localhost:3000
```

Then sign in through the UI with `citizen / password`, submit a synthetic service request and confirm the appearance of a tracking number and notification.
