CREATE EXTENSION IF NOT EXISTS postgis;

CREATE TABLE organizations (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL UNIQUE,
    code VARCHAR(40) NOT NULL UNIQUE,
    description TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE departments (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL REFERENCES organizations(id),
    name VARCHAR(200) NOT NULL,
    code VARCHAR(40) NOT NULL UNIQUE,
    description TEXT,
    service_area_geom GEOMETRY(MULTIPOLYGON, 4326),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(80) NOT NULL UNIQUE,
    email VARCHAR(200) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(200) NOT NULL,
    role VARCHAR(60) NOT NULL,
    department_id BIGINT REFERENCES departments(id),
    citizen_id BIGINT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_department ON users(department_id);

CREATE TABLE citizens (
    id BIGSERIAL PRIMARY KEY,
    citizen_number VARCHAR(40) NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(200) NOT NULL UNIQUE,
    phone VARCHAR(40),
    address_line1 VARCHAR(250),
    address_line2 VARCHAR(250),
    city VARCHAR(100),
    postal_code VARCHAR(20),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    geom GEOMETRY(Point, 4326),
    notification_preferences VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_citizens_name ON citizens(last_name, first_name);
CREATE INDEX idx_citizens_geom ON citizens USING GIST (geom);

ALTER TABLE users ADD CONSTRAINT fk_users_citizen FOREIGN KEY (citizen_id) REFERENCES citizens(id);

CREATE TABLE request_categories (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(60) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    department_id BIGINT REFERENCES departments(id),
    default_sla_hours INTEGER NOT NULL DEFAULT 72,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE service_requests (
    id BIGSERIAL PRIMARY KEY,
    request_number VARCHAR(40) NOT NULL UNIQUE,
    citizen_id BIGINT NOT NULL REFERENCES citizens(id),
    category_id BIGINT NOT NULL REFERENCES request_categories(id),
    department_id BIGINT REFERENCES departments(id),
    assigned_user_id BIGINT REFERENCES users(id),
    title VARCHAR(250) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(60) NOT NULL,
    priority VARCHAR(30) NOT NULL DEFAULT 'NORMAL',
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    geom GEOMETRY(Point, 4326) NOT NULL,
    investigation_notes TEXT,
    resolution_details TEXT,
    rejected_reason TEXT,
    resolved_at TIMESTAMPTZ,
    closed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_requests_status ON service_requests(status);
CREATE INDEX idx_requests_category ON service_requests(category_id);
CREATE INDEX idx_requests_department ON service_requests(department_id);
CREATE INDEX idx_requests_citizen ON service_requests(citizen_id);
CREATE INDEX idx_requests_geom ON service_requests USING GIST (geom);

CREATE TABLE request_assignments (
    id BIGSERIAL PRIMARY KEY,
    request_id BIGINT NOT NULL REFERENCES service_requests(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(id),
    assigned_by VARCHAR(100),
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_assignments_request ON request_assignments(request_id);

CREATE TABLE request_attachments (
    id BIGSERIAL PRIMARY KEY,
    request_id BIGINT NOT NULL REFERENCES service_requests(id) ON DELETE CASCADE,
    file_name VARCHAR(255) NOT NULL,
    content_type VARCHAR(120) NOT NULL,
    file_size BIGINT NOT NULL,
    storage_path VARCHAR(500) NOT NULL,
    uploaded_by VARCHAR(100),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE request_feedback (
    id BIGSERIAL PRIMARY KEY,
    request_id BIGINT NOT NULL UNIQUE REFERENCES service_requests(id) ON DELETE CASCADE,
    citizen_id BIGINT NOT NULL REFERENCES citizens(id),
    rating INTEGER NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE road_assets (
    id BIGSERIAL PRIMARY KEY,
    road_code VARCHAR(60) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    road_type VARCHAR(60),
    condition_status VARCHAR(60) NOT NULL,
    length_meters NUMERIC(12,2),
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    geom GEOMETRY(Point, 4326) NOT NULL,
    contractor_id BIGINT,
    last_inspection_date DATE,
    next_inspection_date DATE,
    repair_status VARCHAR(60),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_roads_geom ON road_assets USING GIST (geom);

CREATE TABLE infrastructure_assets (
    id BIGSERIAL PRIMARY KEY,
    asset_code VARCHAR(60) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    asset_type VARCHAR(80) NOT NULL,
    condition_status VARCHAR(60) NOT NULL,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    geom GEOMETRY(Point, 4326) NOT NULL,
    installed_date DATE,
    inspection_date DATE,
    metadata JSONB,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_infra_geom ON infrastructure_assets USING GIST (geom);

CREATE TABLE maintenance_tasks (
    id BIGSERIAL PRIMARY KEY,
    task_number VARCHAR(40) NOT NULL UNIQUE,
    title VARCHAR(250) NOT NULL,
    asset_type VARCHAR(80) NOT NULL,
    asset_id BIGINT,
    department_id BIGINT REFERENCES departments(id),
    assigned_user_id BIGINT REFERENCES users(id),
    contractor_id BIGINT,
    status VARCHAR(60) NOT NULL,
    priority VARCHAR(30) NOT NULL DEFAULT 'NORMAL',
    scheduled_date DATE,
    started_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ,
    estimated_cost NUMERIC(16,2),
    actual_cost NUMERIC(16,2),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    geom GEOMETRY(Point, 4326),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_tasks_status ON maintenance_tasks(status);
CREATE INDEX idx_tasks_geom ON maintenance_tasks USING GIST (geom);

CREATE TABLE inspections (
    id BIGSERIAL PRIMARY KEY,
    asset_type VARCHAR(80) NOT NULL,
    asset_id BIGINT NOT NULL,
    inspector_id BIGINT REFERENCES users(id),
    inspection_date DATE NOT NULL,
    condition_score INTEGER NOT NULL CHECK (condition_score BETWEEN 0 AND 100),
    findings TEXT,
    recommendation TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE waste_collection_schedules (
    id BIGSERIAL PRIMARY KEY,
    route_code VARCHAR(60) NOT NULL UNIQUE,
    route_name VARCHAR(200) NOT NULL,
    collection_day VARCHAR(30) NOT NULL,
    start_time TIME NOT NULL,
    vehicle_plate VARCHAR(40),
    assigned_user_id BIGINT REFERENCES users(id),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE waste_collection_records (
    id BIGSERIAL PRIMARY KEY,
    schedule_id BIGINT REFERENCES waste_collection_schedules(id),
    route_code VARCHAR(60) NOT NULL,
    collected_at TIMESTAMPTZ NOT NULL,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    geom GEOMETRY(Point, 4326) NOT NULL,
    waste_type VARCHAR(60) NOT NULL,
    volume_liters NUMERIC(12,2),
    weight_kg NUMERIC(12,2),
    status VARCHAR(40) NOT NULL,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_waste_records_geom ON waste_collection_records USING GIST (geom);
CREATE INDEX idx_waste_records_time ON waste_collection_records(collected_at);

CREATE TABLE waste_missed_reports (
    id BIGSERIAL PRIMARY KEY,
    schedule_id BIGINT REFERENCES waste_collection_schedules(id),
    citizen_id BIGINT REFERENCES citizens(id),
    address TEXT NOT NULL,
    report_date DATE NOT NULL,
    status VARCHAR(40) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE water_assets (
    id BIGSERIAL PRIMARY KEY,
    asset_code VARCHAR(60) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    asset_type VARCHAR(80) NOT NULL,
    status VARCHAR(60) NOT NULL,
    capacity_m3 NUMERIC(14,2),
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    geom GEOMETRY(Point, 4326) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_water_geom ON water_assets USING GIST (geom);

CREATE TABLE water_telemetry (
    id BIGSERIAL PRIMARY KEY,
    asset_id BIGINT NOT NULL REFERENCES water_assets(id),
    recorded_at TIMESTAMPTZ NOT NULL,
    level_percent NUMERIC(6,2),
    pressure_bar NUMERIC(8,3),
    flow_m3_per_hour NUMERIC(12,3),
    quality_index NUMERIC(6,2),
    simulated BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_water_telemetry_asset_time ON water_telemetry(asset_id, recorded_at DESC);

CREATE TABLE water_quality_records (
    id BIGSERIAL PRIMARY KEY,
    asset_id BIGINT NOT NULL REFERENCES water_assets(id),
    sampled_at TIMESTAMPTZ NOT NULL,
    ph NUMERIC(5,2),
    turbidity_ntu NUMERIC(8,3),
    chlorine_mg_l NUMERIC(8,3),
    laboratory VARCHAR(150),
    result VARCHAR(40) NOT NULL,
    simulated BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE streetlight_assets (
    id BIGSERIAL PRIMARY KEY,
    asset_code VARCHAR(60) NOT NULL UNIQUE,
    location_description VARCHAR(250) NOT NULL,
    status VARCHAR(60) NOT NULL,
    lamp_type VARCHAR(60),
    wattage INTEGER,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    geom GEOMETRY(Point, 4326) NOT NULL,
    installed_date DATE,
    last_maintenance_date DATE,
    energy_kwh_today NUMERIC(10,3),
    simulated BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_streetlight_geom ON streetlight_assets USING GIST (geom);

CREATE TABLE iot_devices (
    id BIGSERIAL PRIMARY KEY,
    device_key VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    device_type VARCHAR(80) NOT NULL,
    category VARCHAR(80) NOT NULL,
    status VARCHAR(40) NOT NULL,
    secret_hash VARCHAR(255) NOT NULL,
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    geom GEOMETRY(Point, 4326),
    last_seen_at TIMESTAMPTZ,
    simulated BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_devices_geom ON iot_devices USING GIST (geom);

CREATE TABLE device_telemetry (
    id BIGSERIAL PRIMARY KEY,
    device_id BIGINT NOT NULL REFERENCES iot_devices(id),
    recorded_at TIMESTAMPTZ NOT NULL,
    metric_name VARCHAR(80) NOT NULL,
    metric_value NUMERIC(18,4) NOT NULL,
    unit VARCHAR(40),
    simulated BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_telemetry_device_time ON device_telemetry(device_id, recorded_at DESC);

CREATE TABLE emergency_incidents (
    id BIGSERIAL PRIMARY KEY,
    incident_number VARCHAR(40) NOT NULL UNIQUE,
    title VARCHAR(250) NOT NULL,
    incident_type VARCHAR(80) NOT NULL,
    priority VARCHAR(30) NOT NULL,
    status VARCHAR(40) NOT NULL,
    description TEXT,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    geom GEOMETRY(Point, 4326) NOT NULL,
    response_team_id BIGINT,
    reported_by VARCHAR(100),
    resolved_at TIMESTAMPTZ,
    resolution_report TEXT,
    official_dispatch BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_incidents_geom ON emergency_incidents USING GIST (geom);
CREATE INDEX idx_incidents_status ON emergency_incidents(status);

CREATE TABLE response_teams (
    id BIGSERIAL PRIMARY KEY,
    team_code VARCHAR(60) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    team_type VARCHAR(80) NOT NULL,
    leader_name VARCHAR(150),
    contact_phone VARCHAR(40),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);
ALTER TABLE emergency_incidents ADD CONSTRAINT fk_incident_team FOREIGN KEY (response_team_id) REFERENCES response_teams(id);

CREATE TABLE incident_timeline (
    id BIGSERIAL PRIMARY KEY,
    incident_id BIGINT NOT NULL REFERENCES emergency_incidents(id) ON DELETE CASCADE,
    event VARCHAR(200) NOT NULL,
    details TEXT,
    event_time TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE contractors (
    id BIGSERIAL PRIMARY KEY,
    contractor_code VARCHAR(60) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    contact_email VARCHAR(200),
    contact_phone VARCHAR(40),
    specialization VARCHAR(150),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE municipal_budgets (
    id BIGSERIAL PRIMARY KEY,
    department_id BIGINT NOT NULL REFERENCES departments(id),
    fiscal_year INTEGER NOT NULL,
    category VARCHAR(120) NOT NULL,
    allocated_amount NUMERIC(18,2) NOT NULL,
    spent_amount NUMERIC(18,2) NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0,
    UNIQUE (department_id, fiscal_year, category)
);

CREATE TABLE municipal_projects (
    id BIGSERIAL PRIMARY KEY,
    project_code VARCHAR(60) NOT NULL UNIQUE,
    name VARCHAR(250) NOT NULL,
    department_id BIGINT NOT NULL REFERENCES departments(id),
    contractor_id BIGINT REFERENCES contractors(id),
    budget_id BIGINT REFERENCES municipal_budgets(id),
    status VARCHAR(60) NOT NULL,
    start_date DATE,
    end_date DATE,
    budget_amount NUMERIC(18,2) NOT NULL,
    spent_amount NUMERIC(18,2) NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE contracts (
    id BIGSERIAL PRIMARY KEY,
    contract_number VARCHAR(60) NOT NULL UNIQUE,
    contractor_id BIGINT NOT NULL REFERENCES contractors(id),
    project_id BIGINT REFERENCES municipal_projects(id),
    title VARCHAR(250) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    value NUMERIC(18,2) NOT NULL,
    status VARCHAR(40) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE purchase_requests (
    id BIGSERIAL PRIMARY KEY,
    request_number VARCHAR(60) NOT NULL UNIQUE,
    department_id BIGINT NOT NULL REFERENCES departments(id),
    description VARCHAR(500) NOT NULL,
    amount NUMERIC(18,2) NOT NULL,
    status VARCHAR(40) NOT NULL,
    requested_by VARCHAR(100),
    approved_by VARCHAR(100),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id),
    citizen_id BIGINT REFERENCES citizens(id),
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    channel VARCHAR(40) NOT NULL,
    status VARCHAR(40) NOT NULL,
    read_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_notifications_user ON notifications(user_id, created_at DESC);
CREATE INDEX idx_notifications_citizen ON notifications(citizen_id, created_at DESC);

CREATE TABLE audit_logs (
    id BIGSERIAL PRIMARY KEY,
    actor VARCHAR(100),
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id VARCHAR(60),
    details JSONB,
    ip_address VARCHAR(60),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_audit_created ON audit_logs(created_at DESC);
