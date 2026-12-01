# User Manual

## Access and navigation

Sign in with a username and password. The left sidebar changes with the signed-in role. The top bar shows search, notification state and account controls.

Demo password: `password`.

## Landing page

The public landing page explains the platform modules and provides links to sign in or register. It does not expose operational data.

## Sign in and registration

Enter valid credentials on the sign-in page. A JWT is stored for the browser session and attached to API calls. Citizen users can self-register; administrative users are created by administrators.

## Citizen portal

Citizens can:

- View their profile and_contact details.
- Submit a service request with category, address, description and location.
- Attach a photo to a new request.
- Track submitted requests by status.
- Add feedback after a request is completed.
- Read notifications.

## City command center

Administrators and officers see:

- Open request counts by status and priority.
- GIS map of incidents and assets.
- Operational status by department.
- Recent telemetry and emergency alerts.
- Role-specific widgets from `/api/v1/dashboard/roles`.

## Service requests

Officers and managers can filter, assign and update requests. Valid status transitions are enforced by the backend. Each transition creates an audit record and event. Attachments can be reviewed from the request detail view.

Typical workflow:

1. Citizen submits request.
2. Officer registers or verifies the request.
3. Manager or officer assigns it to a team/user.
4. Field engineer updates progress.
5. Request is resolved and closed.
6. Citizen provides feedback.

## Roads, waste, water and streetlights

These pages provide CRUD views over operational resources:

- Roads: road assets, condition and inspection records.
- Waste: collection schedules, collection records and missed reports.
- Water: water assets, telemetry and quality records.
- Streetlights: assets and linked IoT devices.

Delete actions are limited to `SUPER_ADMIN` and `CITY_ADMIN`.

## GIS map

The GIS page shows nearby spatial features and analytics. Select a location or use the provided coordinates to query nearby assets. All bundled locations are synthetic.

## IoT monitoring

The IoT page shows device status and recent telemetry. Use simulation controls to generate readings when `SIMULATED_TELEMETRY=true`. MQTT ingestion is disabled by default and intended for local demonstration only.

## Emergency incidents

Emergency response officers can:

- Register a simulated incident with severity and location.
- Assign a response team.
- Update incident status.
- Review the incident timeline.

The platform never contacts emergency services. `officialDispatch` remains false.

## Finance, contracts and projects

Administrative users can review budgets, projects, contracts, contractors and purchase requests. These records are synthetic and intended to demonstrate municipal finance workflows.

## Analytics and exports

The analytics page shows summary metrics and supports CSV/PDF export through the backend. Metrics are generated from synthetic records.

## Administration

Administrators can list and create users and enable/disable accounts. Roles should follow least privilege:

- Use `CITY_ADMIN` for city-wide configuration.
- Use `MUNICIPAL_OFFICER` for daily service operations.
- Use `DEPARTMENT_MANAGER` for department workflows.
- Use `FIELD_ENGINEER` and `MAINTENANCE_WORKER` for assigned work.
- Use `EMERGENCY_RESPONSE_OFFICER` for simulated incidents.
- Use `AUDITOR` for oversight.

## Settings and notifications

Users can view account information and notification history. Security-sensitive settings should be changed by administrators and deployment operators, not through the demo UI.
