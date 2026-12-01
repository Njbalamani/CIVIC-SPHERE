# API Reference

## Base URL

Development through Vite: `/api/v1`, proxied to `http://localhost:8080`.

Direct backend: `http://localhost:8080/api/v1`.

Interactive OpenAPI documentation: `http://localhost:8080/swagger-ui.html`.

## Authentication

Most endpoints require a JWT:

```http
Authorization: Bearer <token>
```

Obtain a token:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"citizen","password":"password"}'
```

Register a citizen account:

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"username":"newcitizen","email":"new@example.test","password":"password","fullName":"New Citizen"}'
```

## Error and page formats

Errors use:

```json
{
  "timestamp": "2026-12-01T00:00:00Z",
  "status": 400,
  "error": "Validation failed",
  "fields": { "title": "Title is required" }
}
```

Paged responses use:

```json
{
  "content": [],
  "page": 0,
  "size": 20,
  "totalElements": 0,
  "totalPages": 0
}
```

## Endpoints

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/v1/auth/login` | Authenticate and receive JWT |
| POST | `/api/v1/auth/register` | Register a synthetic citizen account |
| GET | `/api/v1/citizens` | List citizens, privileged roles |
| GET | `/api/v1/citizens/me` | Current citizen profile |
| PUT | `/api/v1/citizens/me` | Update current citizen profile |
| GET | `/api/v1/citizens/{id}` | Citizen detail, privileged roles |
| GET | `/api/v1/service-requests` | Paged requests filtered by role |
| GET | `/api/v1/service-requests/mine` | Current citizen's requests |
| GET | `/api/v1/service-requests/{id}` | Request detail with ownership checks |
| POST | `/api/v1/service-requests` | Submit a request |
| POST | `/api/v1/service-requests/with-photo` | Submit a request with multipart photo |
| POST | `/api/v1/service-requests/{id}/attachments` | Add attachment |
| GET | `/api/v1/service-requests/{id}/attachments` | List attachments |
| POST | `/api/v1/service-requests/{id}/register` | Officer registration action |
| POST | `/api/v1/service-requests/{id}/assign` | Assign request |
| PATCH | `/api/v1/service-requests/{id}/status` | Apply valid status transition |
| POST | `/api/v1/service-requests/{id}/feedback` | Citizen feedback |
| GET | `/api/v1/dashboard/command` | City command center metrics |
| GET | `/api/v1/dashboard/roles` | Role-specific dashboard widgets |
| GET | `/api/v1/resources` | Supported resource names |
| GET/POST | `/api/v1/resources/{resource}` | List or create operational resource |
| GET/PUT/DELETE | `/api/v1/resources/{resource}/{id}` | Read, update or delete resource |
| GET | `/api/v1/gis/nearby` | Nearby geospatial features |
| GET | `/api/v1/gis/analytics` | Spatial analytics summary |
| GET | `/api/v1/iot/status` | IoT fleet status |
| POST | `/api/v1/iot/telemetry` | Ingest device telemetry |
| POST | `/api/v1/iot/simulate` | Generate simulated telemetry |
| GET | `/api/v1/emergency/incidents` | Incident list |
| GET | `/api/v1/emergency/incidents/{id}` | Incident detail |
| POST | `/api/v1/emergency/incidents` | Register a simulated incident |
| POST | `/api/v1/emergency/incidents/{id}/assign-team` | Assign response team |
| PATCH | `/api/v1/emergency/incidents/{id}/status` | Update incident status |
| GET | `/api/v1/emergency/incidents/{id}/timeline` | Incident timeline |
| GET | `/api/v1/emergency/teams` | Response teams |
| GET | `/api/v1/analytics/summary` | Operational analytics summary |
| GET | `/api/v1/analytics/export.csv` | CSV export |
| GET | `/api/v1/analytics/export.pdf` | PDF export |
| GET | `/api/v1/notifications` | Current user notifications |
| POST | `/api/v1/notifications/{id}/read` | Mark notification read |
| GET | `/api/v1/admin/users` | User administration |
| POST | `/api/v1/admin/users` | Create user |
| PATCH | `/api/v1/admin/users/{id}/status` | Enable/disable user |

## Operational resources

`GET /api/v1/resources` returns the supported keys:

```text
budgets, contracts, contractors, infrastructure, inspections, iot-devices,
maintenance-tasks, projects, purchase-requests, response-teams, roads,
streetlights, waste-records, waste-schedules, water-assets, water-quality
```

## GIS example

```bash
curl -H "Authorization: Bearer $TOKEN" \
  'http://localhost:8080/api/v1/gis/nearby?latitude=37.7749&longitude=-122.4194&radiusMeters=2000'
```

## Request submission example

```bash
curl -X POST http://localhost:8080/api/v1/service-requests \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{
    "categoryId": 1,
    "title": "Pothole near civic center",
    "description": "Synthetic demonstration request",
    "address": "100 Civic Plaza",
    "latitude": 37.7749,
    "longitude": -122.4194,
    "priority": "HIGH"
  }'
```

## Real-time channel

The backend exposes STOMP/SockJS at `/ws`. The SPA connects through the Nginx `/ws` proxy and receives request, telemetry and notification updates.

## Role notes

- `SUPER_ADMIN` and `CITY_ADMIN` have broad administrative access.
- `MUNICIPAL_OFFICER` and `DEPARTMENT_MANAGER` manage service workflows and operations.
- `FIELD_ENGINEER` and `MAINTENANCE_WORKER` update assigned operational work.
- `EMERGENCY_RESPONSE_OFFICER` manages simulated incidents and teams.
- `CITIZEN` can submit and read only their own requests and feedback.
- `AUDITOR` is designed for read-oriented oversight views.
