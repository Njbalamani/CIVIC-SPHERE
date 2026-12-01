# Entity Relationship Diagram

```mermaid
erDiagram
  USER ||--o{ MUNICIPAL_SERVICE_REQUEST : submits
  USER ||--o{ AUDIT_LOG : produces
  USER ||--o{ NOTIFICATION : receives
  CITIZEN ||--|| USER : has_account
  CITIZEN ||--o{ MUNICIPAL_SERVICE_REQUEST : files
  ORGANIZATION ||--o{ DEPARTMENT : contains
  DEPARTMENT ||--o{ USER : employs
  REQUEST_CATEGORY ||--o{ MUNICIPAL_SERVICE_REQUEST : classifies
  MUNICIPAL_SERVICE_REQUEST ||--o{ REQUEST_ASSIGNMENT : assigned_by
  MUNICIPAL_SERVICE_REQUEST ||--o{ REQUEST_ATTACHMENT : has
  MUNICIPAL_SERVICE_REQUEST ||--o{ REQUEST_FEEDBACK : receives
  MUNICIPAL_SERVICE_REQUEST ||--o{ INCIDENT_TIMELINE : records
  ROAD_ASSET ||--o{ INSPECTION : inspected_by
  ROAD_ASSET ||--o{ MAINTENANCE_TASK : scheduled_for
  INFRASTRUCTURE_ASSET ||--o{ MAINTENANCE_TASK : scheduled_for
  WATER_ASSET ||--o{ WATER_TELEMETRY : emits
  WATER_ASSET ||--o{ WATER_QUALITY_RECORD : measured_by
  WASTE_COLLECTION_SCHEDULE ||--o{ WASTE_COLLECTION_RECORD : produces
  WASTE_COLLECTION_SCHEDULE ||--o{ WASTE_MISSED_REPORT : generates
  STREETLIGHT_ASSET ||--o{ IOT_DEVICE : monitored_by
  IOT_DEVICE ||--o{ DEVICE_TELEMETRY : emits
  EMERGENCY_INCIDENT ||--o{ INCIDENT_TIMELINE : tracks
  EMERGENCY_INCIDENT ||--o| RESPONSE_TEAM : assigned_to
  CONTRACTOR ||--o{ MAINTENANCE_TASK : performs
  CONTRACTOR ||--o{ CONTRACT : awarded
  MUNICIPAL_BUDGET ||--o{ MUNICIPAL_PROJECT : funds
  MUNICIPAL_PROJECT ||--o{ CONTRACT : governed_by
  MUNICIPAL_PROJECT ||--o{ PURCHASE_REQUEST : requests

  USER {
    bigint id PK
    string username UK
    string email UK
    string role
    boolean enabled
    string passwordHash
  }
  CITIZEN {
    bigint id PK
    bigint userId FK
    string fullName
    string nationalIdMasked
    string phone
    string address
    decimal latitude
    decimal longitude
    geometry geom
  }
  ORGANIZATION {
    bigint id PK
    string name
    string code UK
  }
  DEPARTMENT {
    bigint id PK
    bigint organizationId FK
    string name
    string code UK
  }
  REQUEST_CATEGORY {
    bigint id PK
    string code UK
    string name
    string department
  }
  MUNICIPAL_SERVICE_REQUEST {
    bigint id PK
    string requestNumber UK
    bigint citizenId FK
    bigint categoryId FK
    string title
    string description
    string address
    decimal latitude
    decimal longitude
    geometry geom
    string status
    string priority
  }
  REQUEST_ASSIGNMENT {
    bigint id PK
    bigint requestId FK
    bigint assigneeId FK
    string assignedBy
    instant assignedAt
  }
  REQUEST_ATTACHMENT {
    bigint id PK
    bigint requestId FK
    string fileName
    string contentType
    string storagePath
  }
  REQUEST_FEEDBACK {
    bigint id PK
    bigint requestId FK
    int rating
    string comment
  }
  ROAD_ASSET {
    bigint id PK
    string assetCode UK
    string roadName
    string condition
    decimal latitude
    decimal longitude
    geometry geom
  }
  INFRASTRUCTURE_ASSET {
    bigint id PK
    string assetCode UK
    string assetType
    string status
    decimal latitude
    decimal longitude
    geometry geom
  }
  MAINTENANCE_TASK {
    bigint id PK
    string taskNumber UK
    bigint assetId FK
    string status
    string priority
    instant scheduledFor
  }
  INSPECTION {
    bigint id PK
    bigint assetId FK
    instant inspectedAt
    string inspector
    string result
  }
  WASTE_COLLECTION_SCHEDULE {
    bigint id PK
    string zone
    string collectionDay
    string routeCode
  }
  WASTE_COLLECTION_RECORD {
    bigint id PK
    bigint scheduleId FK
    instant collectedAt
    string status
    decimal weightKg
  }
  WASTE_MISSED_REPORT {
    bigint id PK
    bigint scheduleId FK
    instant reportedAt
    string status
  }
  WATER_ASSET {
    bigint id PK
    string assetCode UK
    string assetType
    decimal latitude
    decimal longitude
    geometry geom
  }
  WATER_TELEMETRY {
    bigint id PK
    bigint assetId FK
    instant recordedAt
    decimal pressurePsi
    decimal flowRate
    decimal turbidityNtu
  }
  WATER_QUALITY_RECORD {
    bigint id PK
    bigint assetId FK
    instant sampledAt
    decimal ph
    decimal chlorineMgL
    string complianceStatus
  }
  STREETLIGHT_ASSET {
    bigint id PK
    string poleCode UK
    decimal latitude
    decimal longitude
    geometry geom
    string lampType
    boolean active
  }
  IOT_DEVICE {
    bigint id PK
    string deviceCode UK
    string deviceType
    string status
    boolean simulated
    string secretHash
  }
  DEVICE_TELEMETRY {
    bigint id PK
    bigint deviceId FK
    instant recordedAt
    jsonb payload
    decimal latitude
    decimal longitude
  }
  EMERGENCY_INCIDENT {
    bigint id PK
    string incidentNumber UK
    string incidentType
    string severity
    string status
    decimal latitude
    decimal longitude
    geometry geom
    boolean officialDispatch
  }
  RESPONSE_TEAM {
    bigint id PK
    string name
    string specialty
    string status
  }
  INCIDENT_TIMELINE {
    bigint id PK
    bigint incidentId FK
    instant eventAt
    string eventType
    string detail
  }
  CONTRACTOR {
    bigint id PK
    string name
    string registrationNumber UK
    string contactEmail
  }
  MUNICIPAL_BUDGET {
    bigint id PK
    int fiscalYear
    string department
    decimal allocatedAmount
    decimal spentAmount
  }
  MUNICIPAL_PROJECT {
    bigint id PK
    string projectCode UK
    string name
    string status
    decimal budgetAmount
  }
  CONTRACT {
    bigint id PK
    string contractNumber UK
    bigint contractorId FK
    bigint projectId FK
    decimal value
    string status
  }
  PURCHASE_REQUEST {
    bigint id PK
    bigint projectId FK
    string description
    decimal amount
    string status
  }
  NOTIFICATION {
    bigint id PK
    bigint userId FK
    string title
    string message
    boolean read
  }
  AUDIT_LOG {
    bigint id PK
    string actor
    string action
    string entityType
    bigint entityId
    jsonb changes
  }
```

The migration files are the source of truth for exact columns, constraints and indexes: `backend/src/main/resources/db/migration/V1__initial_schema.sql`, `V2__synthetic_seed.sql` and `V3__geometry_triggers.sql`.
