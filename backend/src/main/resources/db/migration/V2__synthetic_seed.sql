CREATE EXTENSION IF NOT EXISTS pgcrypto;

INSERT INTO organizations (id, name, code, description) VALUES (1, 'City of Meridian (Synthetic)', 'MERIDIAN', 'Synthetic demonstration municipality for CivicSphere') OVERRIDING SYSTEM VALUE;

INSERT INTO departments (id, organization_id, name, code, description, service_area_geom) VALUES
(1, 1, 'Public Works', 'PUBLIC_WORKS', 'Roads, drainage and public infrastructure', ST_GeomFromText('MULTIPOLYGON(((-122.55 37.70,-122.30 37.70,-122.30 37.90,-122.55 37.90,-122.55 37.70)))', 4326)),
(2, 1, 'Water Resources', 'WATER', 'Water distribution and quality', ST_GeomFromText('MULTIPOLYGON(((-122.55 37.70,-122.30 37.70,-122.30 37.90,-122.55 37.90,-122.55 37.70)))', 4326)),
(3, 1, 'Waste Management', 'WASTE', 'Collection routes and disposal', ST_GeomFromText('MULTIPOLYGON(((-122.55 37.70,-122.30 37.70,-122.30 37.90,-122.55 37.90,-122.55 37.70)))', 4326)),
(4, 1, 'Emergency Response', 'EMERGENCY', 'Incident coordination and response', ST_GeomFromText('MULTIPOLYGON(((-122.55 37.70,-122.30 37.70,-122.30 37.90,-122.55 37.90,-122.55 37.70)))', 4326)),
(5, 1, 'IT & IoT', 'IT_IOT', 'Device platform and telemetry', ST_GeomFromText('MULTIPOLYGON(((-122.55 37.70,-122.30 37.70,-122.30 37.90,-122.55 37.90,-122.55 37.70)))', 4326))
OVERRIDING SYSTEM VALUE;

INSERT INTO request_categories (id, code, name, description, department_id, default_sla_hours) VALUES
(1, 'ROAD_DAMAGE', 'Road damage', 'Potholes, cracks and road surface defects', 1, 72),
(2, 'STREETLIGHT_FAILURE', 'Streetlight failure', 'Non-working or damaged streetlights', 5, 48),
(3, 'WATER_LEAKAGE', 'Water leakage', 'Reported leaks and water loss', 2, 48),
(4, 'WASTE_COLLECTION', 'Waste collection', 'Missed or problematic waste collection', 3, 24),
(5, 'DRAINAGE', 'Drainage problems', 'Blocked drains and flooding', 1, 48),
(6, 'PUBLIC_PROPERTY_DAMAGE', 'Public property damage', 'Damage to municipal property', 1, 96),
(7, 'TRAFFIC_SIGNAL', 'Traffic signal problems', 'Signal and signage faults', 1, 24),
(8, 'PUBLIC_SAFETY', 'Public safety concerns', 'Hazards and safety issues', 4, 4)
OVERRIDING SYSTEM VALUE;

INSERT INTO citizens (id, citizen_number, first_name, last_name, email, phone, address_line1, city, postal_code, latitude, longitude, geom, notification_preferences) VALUES
(1, 'CIT-000001', 'Avery', 'Stone', 'avery.stone@example.test', '+1-555-0101', '12 Cedar Street', 'Meridian', '94010', 37.7749, -122.4194, ST_SetSRID(ST_MakePoint(-122.4194, 37.7749), 4326), 'EMAIL,SMS'),
(2, 'CIT-000002', 'Jordan', 'Rivera', 'jordan.rivera@example.test', '+1-555-0102', '88 Pine Avenue', 'Meridian', '94011', 37.7812, -122.4088, ST_SetSRID(ST_MakePoint(-122.4088, 37.7812), 4326), 'EMAIL'),
(3, 'CIT-000003', 'Morgan', 'Chen', 'morgan.chen@example.test', '+1-555-0103', '5 Bayview Lane', 'Meridian', '94012', 37.7691, -122.4421, ST_SetSRID(ST_MakePoint(-122.4421, 37.7691), 4326), 'EMAIL'),
(4, 'CIT-000004', 'Riley', 'Patel', 'riley.patel@example.test', '+1-555-0104', '41 Market Road', 'Meridian', '94013', 37.7877, -122.3972, ST_SetSRID(ST_MakePoint(-122.3972, 37.7877), 4326), 'SMS'),
(5, 'CIT-000005', 'Taylor', 'Brooks', 'taylor.brooks@example.test', '+1-555-0105', '9 Lake Street', 'Meridian', '94014', 37.7604, -122.4311, ST_SetSRID(ST_MakePoint(-122.4311, 37.7604), 4326), 'EMAIL')
OVERRIDING SYSTEM VALUE;

INSERT INTO users (id, username, email, password_hash, full_name, role, department_id, citizen_id, active) VALUES
(1, 'superadmin', 'superadmin@civicsphere.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Super Administrator', 'SUPER_ADMIN', NULL, NULL, TRUE),
(2, 'cityadmin', 'cityadmin@civicsphere.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'City Administrator', 'CITY_ADMIN', NULL, NULL, TRUE),
(3, 'officer', 'officer@civicsphere.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Municipal Officer', 'MUNICIPAL_OFFICER', 1, NULL, TRUE),
(4, 'manager', 'manager@civicsphere.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Department Manager', 'DEPARTMENT_MANAGER', 2, NULL, TRUE),
(5, 'engineer', 'engineer@civicsphere.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Field Engineer', 'FIELD_ENGINEER', 1, NULL, TRUE),
(6, 'worker', 'worker@civicsphere.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Maintenance Worker', 'MAINTENANCE_WORKER', 3, NULL, TRUE),
(7, 'emergency', 'emergency@civicsphere.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Emergency Response Officer', 'EMERGENCY_RESPONSE_OFFICER', 4, NULL, TRUE),
(8, 'citizen', 'citizen@example.test', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Avery Stone', 'CITIZEN', NULL, 1, TRUE),
(9, 'auditor', 'auditor@civicsphere.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Auditor', 'AUDITOR', NULL, NULL, TRUE)
OVERRIDING SYSTEM VALUE;

INSERT INTO service_requests (id, request_number, citizen_id, category_id, department_id, assigned_user_id, title, description, status, priority, latitude, longitude, geom, investigation_notes, resolved_at) VALUES
(1, 'SR-2026-00001', 1, 1, 1, 5, 'Pothole on Cedar Street', 'Deep pothole near intersection causing vehicle damage', 'IN_PROGRESS', 'HIGH', 37.7749, -122.4194, ST_SetSRID(ST_MakePoint(-122.4194, 37.7749), 4326), 'Inspection confirmed 30cm depth', NULL),
(2, 'SR-2026-00002', 2, 2, 5, NULL, 'Streetlight out on Pine Avenue', 'Two consecutive lights are not working at night', 'ASSIGNED', 'NORMAL', 37.7812, -122.4088, ST_SetSRID(ST_MakePoint(-122.4088, 37.7812), 4326), NULL, NULL),
(3, 'SR-2026-00003', 3, 3, 2, 4, 'Water leak on Bayview Lane', 'Water seeping from pavement near hydrant', 'UNDER_INVESTIGATION', 'HIGH', 37.7691, -122.4421, ST_SetSRID(ST_MakePoint(-122.4421, 37.7691), 4326), 'Pressure drop observed', NULL),
(4, 'SR-2026-00004', 4, 4, 3, 6, 'Missed waste collection', 'Collection truck did not service Market Road', 'RESOLVED', 'NORMAL', 37.7877, -122.3972, ST_SetSRID(ST_MakePoint(-122.3972, 37.7877), 4326), NULL, now() - interval '2 days'),
(5, 'SR-2026-00005', 5, 5, 1, NULL, 'Blocked storm drain', 'Drain blocked after heavy rain', 'SUBMITTED', 'NORMAL', 37.7604, -122.4311, ST_SetSRID(ST_MakePoint(-122.4311, 37.7604), 4326), NULL, NULL)
OVERRIDING SYSTEM VALUE;

INSERT INTO road_assets (id, road_code, name, road_type, condition_status, length_meters, latitude, longitude, geom, contractor_id, last_inspection_date, next_inspection_date, repair_status) VALUES
(1, 'RD-001', 'Cedar Street', 'ARTERIAL', 'FAIR', 1800.00, 37.7749, -122.4194, ST_SetSRID(ST_MakePoint(-122.4194, 37.7749), 4326), 1, CURRENT_DATE - 30, CURRENT_DATE + 60, 'SCHEDULED'),
(2, 'RD-002', 'Pine Avenue', 'COLLECTOR', 'GOOD', 1200.00, 37.7812, -122.4088, ST_SetSRID(ST_MakePoint(-122.4088, 37.7812), 4326), 1, CURRENT_DATE - 10, CURRENT_DATE + 80, 'NONE'),
(3, 'RD-003', 'Bayview Lane', 'LOCAL', 'POOR', 800.00, 37.7691, -122.4421, ST_SetSRID(ST_MakePoint(-122.4421, 37.7691), 4326), 2, CURRENT_DATE - 5, CURRENT_DATE + 14, 'IN_PROGRESS')
OVERRIDING SYSTEM VALUE;

INSERT INTO infrastructure_assets (id, asset_code, name, asset_type, condition_status, latitude, longitude, geom, installed_date, inspection_date, metadata) VALUES
(1, 'INF-001', 'Cedar Street Bridge', 'BRIDGE', 'FAIR', 37.7735, -122.4170, ST_SetSRID(ST_MakePoint(-122.4170, 37.7735), 4326), '2008-06-01', CURRENT_DATE - 20, '{"material":"concrete"}'::jsonb),
(2, 'INF-002', 'Central Drainage Pump', 'DRAINAGE', 'GOOD', 37.7830, -122.4100, ST_SetSRID(ST_MakePoint(-122.4100, 37.7830), 4326), '2019-03-15', CURRENT_DATE - 8, '{"capacity":"450 m3/h"}'::jsonb)
OVERRIDING SYSTEM VALUE;

INSERT INTO maintenance_tasks (id, task_number, title, asset_type, asset_id, department_id, assigned_user_id, contractor_id, status, priority, scheduled_date, started_at, estimated_cost, latitude, longitude, geom) VALUES
(1, 'MT-2026-00001', 'Repair pothole cluster on Cedar Street', 'ROAD', 1, 1, 5, 1, 'IN_PROGRESS', 'HIGH', CURRENT_DATE, now() - interval '1 day', 12500.00, 37.7749, -122.4194, ST_SetSRID(ST_MakePoint(-122.4194, 37.7749), 4326)),
(2, 'MT-2026-00002', 'Replace failed streetlights on Pine Avenue', 'STREETLIGHT', 2, 5, 5, 1, 'SCHEDULED', 'NORMAL', CURRENT_DATE + 2, NULL, 3800.00, 37.7812, -122.4088, ST_SetSRID(ST_MakePoint(-122.4088, 37.7812), 4326))
OVERRIDING SYSTEM VALUE;

INSERT INTO contractors (id, contractor_code, name, contact_email, contact_phone, specialization) VALUES
(1, 'CON-001', 'Meridian Civil Works (Synthetic)', 'ops@meridian-civil.example.test', '+1-555-0201', 'Roads and drainage'),
(2, 'CON-002', 'Baywater Infrastructure (Synthetic)', 'ops@baywater.example.test', '+1-555-0202', 'Water networks')
OVERRIDING SYSTEM VALUE;

INSERT INTO waste_collection_schedules (id, route_code, route_name, collection_day, start_time, vehicle_plate, assigned_user_id) VALUES
(1, 'WR-001', 'North Loop', 'MONDAY', '06:00', 'CS-W-101', 6),
(2, 'WR-002', 'Central Loop', 'WEDNESDAY', '06:30', 'CS-W-102', 6)
OVERRIDING SYSTEM VALUE;

INSERT INTO waste_collection_records (id, schedule_id, route_code, collected_at, latitude, longitude, geom, waste_type, volume_liters, weight_kg, status) VALUES
(1, 1, 'WR-001', now() - interval '1 day', 37.7790, -122.4140, ST_SetSRID(ST_MakePoint(-122.4140, 37.7790), 4326), 'GENERAL', 2400.00, 1150.00, 'COMPLETED'),
(2, 2, 'WR-002', now() - interval '3 days', 37.7820, -122.4090, ST_SetSRID(ST_MakePoint(-122.4090, 37.7820), 4326), 'RECYCLABLE', 1800.00, 820.00, 'COMPLETED')
OVERRIDING SYSTEM VALUE;

INSERT INTO water_assets (id, asset_code, name, asset_type, status, capacity_m3, latitude, longitude, geom) VALUES
(1, 'WA-001', 'North Reservoir', 'RESERVOIR', 'OPERATIONAL', 25000.00, 37.7900, -122.4300, ST_SetSRID(ST_MakePoint(-122.4300, 37.7900), 4326)),
(2, 'WA-002', 'Bayview Pump Station', 'PUMP_STATION', 'OPERATIONAL', 5000.00, 37.7690, -122.4420, ST_SetSRID(ST_MakePoint(-122.4420, 37.7690), 4326)),
(3, 'WA-003', 'Cedar Distribution Main', 'PIPELINE', 'MAINTENANCE', NULL, 37.7750, -122.4200, ST_SetSRID(ST_MakePoint(-122.4200, 37.7750), 4326))
OVERRIDING SYSTEM VALUE;

INSERT INTO water_telemetry (asset_id, recorded_at, level_percent, pressure_bar, flow_m3_per_hour, quality_index, simulated) VALUES
(1, now() - interval '10 minutes', 72.5, 3.2, 450.0, 96.0, TRUE),
(1, now() - interval '40 minutes', 73.1, 3.25, 445.0, 96.5, TRUE),
(2, now() - interval '12 minutes', 61.0, 4.1, 310.0, 95.0, TRUE)
OVERRIDING SYSTEM VALUE;

INSERT INTO water_quality_records (asset_id, sampled_at, ph, turbidity_ntu, chlorine_mg_l, laboratory, result, simulated) VALUES
(1, now() - interval '2 days', 7.2, 0.18, 1.1, 'Synthetic Lab', 'PASS', TRUE),
(2, now() - interval '1 day', 7.4, 0.22, 1.0, 'Synthetic Lab', 'PASS', TRUE)
OVERRIDING SYSTEM VALUE;

INSERT INTO streetlight_assets (id, asset_code, location_description, status, lamp_type, wattage, latitude, longitude, geom, installed_date, last_maintenance_date, energy_kwh_today, simulated) VALUES
(1, 'SL-001', 'Cedar Street / 4th Avenue', 'ON', 'LED', 90, 37.7748, -122.4198, ST_SetSRID(ST_MakePoint(-122.4198, 37.7748), 4326), '2021-05-10', CURRENT_DATE - 15, 0.72, TRUE),
(2, 'SL-002', 'Pine Avenue / 8th Street', 'FAULT', 'LED', 90, 37.7814, -122.4085, ST_SetSRID(ST_MakePoint(-122.4085, 37.7814), 4326), '2021-05-10', CURRENT_DATE - 90, 0.00, TRUE),
(3, 'SL-003', 'Bayview Lane / Marina', 'ON', 'LED', 120, 37.7693, -122.4418, ST_SetSRID(ST_MakePoint(-122.4418, 37.7693), 4326), '2020-09-01', CURRENT_DATE - 40, 0.96, TRUE)
OVERRIDING SYSTEM VALUE;

INSERT INTO iot_devices (id, device_key, name, device_type, category, status, secret_hash, latitude, longitude, geom, last_seen_at, simulated) VALUES
(1, 'BIN-001', 'Smart Bin North Loop 1', 'BIN_SENSOR', 'WASTE', 'ONLINE', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 37.7790, -122.4140, ST_SetSRID(ST_MakePoint(-122.4140, 37.7790), 4326), now() - interval '5 minutes', TRUE),
(2, 'RES-001', 'North Reservoir Telemetry', 'WATER_SENSOR', 'WATER', 'ONLINE', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 37.7900, -122.4300, ST_SetSRID(ST_MakePoint(-122.4300, 37.7900), 4326), now() - interval '2 minutes', TRUE),
(3, 'SL-002-GW', 'Pine Avenue Streetlight Gateway', 'STREETLIGHT_GATEWAY', 'LIGHTING', 'OFFLINE', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 37.7814, -122.4085, ST_SetSRID(ST_MakePoint(-122.4085, 37.7814), 4326), now() - interval '2 hours', TRUE)
OVERRIDING SYSTEM VALUE;

INSERT INTO device_telemetry (device_id, recorded_at, metric_name, metric_value, unit, simulated) VALUES
(1, now() - interval '5 minutes', 'fill_level_percent', 68.5, 'PERCENT', TRUE),
(2, now() - interval '2 minutes', 'pressure_bar', 3.2, 'BAR', TRUE),
(2, now() - interval '2 minutes', 'level_percent', 72.5, 'PERCENT', TRUE),
(3, now() - interval '2 hours', 'fault_code', 1.0, 'COUNT', TRUE)
OVERRIDING SYSTEM VALUE;

INSERT INTO response_teams (id, team_code, name, team_type, leader_name, contact_phone) VALUES
(1, 'RT-001', 'Rapid Response Alpha', 'GENERAL', 'K. Alvarez', '+1-555-0301'),
(2, 'RT-002', 'Water Incident Team', 'WATER', 'L. Nguyen', '+1-555-0302')
OVERRIDING SYSTEM VALUE;

INSERT INTO emergency_incidents (id, incident_number, title, incident_type, priority, status, description, latitude, longitude, geom, response_team_id, reported_by, official_dispatch) VALUES
(1, 'INC-2026-00001', 'Flooding at Cedar underpass', 'FLOOD', 'HIGH', 'IN_PROGRESS', 'Road underpass flooded after heavy rainfall', 37.7755, -122.4180, ST_SetSRID(ST_MakePoint(-122.4180, 37.7755), 4326), 1, 'operator', FALSE),
(2, 'INC-2026-00002', 'Water main pressure loss', 'WATER', 'CRITICAL', 'REPORTED', 'Pressure loss affecting 200 properties', 37.7695, -122.4410, ST_SetSRID(ST_MakePoint(-122.4410, 37.7695), 4326), 2, 'operator', FALSE)
OVERRIDING SYSTEM VALUE;

INSERT INTO incident_timeline (incident_id, event, details, event_time) VALUES
(1, 'REPORTED', 'Incident registered in CivicSphere', now() - interval '3 hours'),
(1, 'TEAM_ASSIGNED', 'Rapid Response Alpha assigned', now() - interval '2 hours'),
(2, 'REPORTED', 'Incident registered in CivicSphere', now() - interval '45 minutes')
OVERRIDING SYSTEM VALUE;

INSERT INTO municipal_budgets (id, department_id, fiscal_year, category, allocated_amount, spent_amount) VALUES
(1, 1, 2026, 'ROAD_MAINTENANCE', 2500000.00, 420000.00),
(2, 2, 2026, 'WATER_OPERATIONS', 1800000.00, 260000.00),
(3, 3, 2026, 'WASTE_OPERATIONS', 1400000.00, 190000.00),
(4, 4, 2026, 'EMERGENCY', 900000.00, 85000.00)
OVERRIDING SYSTEM VALUE;

INSERT INTO municipal_projects (id, project_code, name, department_id, contractor_id, budget_id, status, start_date, end_date, budget_amount, spent_amount) VALUES
(1, 'PRJ-001', 'Cedar Street rehabilitation', 1, 1, 1, 'IN_PROGRESS', '2026-01-15', '2026-09-30', 750000.00, 210000.00),
(2, 'PRJ-002', 'North reservoir upgrades', 2, 2, 2, 'PLANNED', '2026-04-01', '2026-12-15', 500000.00, 0.00)
OVERRIDING SYSTEM VALUE;

INSERT INTO contracts (contract_number, contractor_id, project_id, title, start_date, end_date, value, status) VALUES
('CTR-2026-001', 1, 1, 'Cedar Street rehabilitation works', '2026-01-10', '2026-10-15', 750000.00, 'ACTIVE'),
('CTR-2026-002', 2, 2, 'North reservoir equipment supply', '2026-03-20', '2026-12-31', 500000.00, 'PENDING')
OVERRIDING SYSTEM VALUE;

INSERT INTO purchase_requests (request_number, department_id, description, amount, status, requested_by) VALUES
('PR-2026-001', 5, 'IoT gateway replacement units', 18500.00, 'PENDING', 'officer'),
('PR-2026-002', 3, 'Collection vehicle spare parts', 9200.00, 'APPROVED', 'worker')
OVERRIDING SYSTEM VALUE;

INSERT INTO notifications (user_id, citizen_id, title, message, channel, status) VALUES
(8, 1, 'Request update', 'Your pothole report is in progress', 'IN_APP', 'SENT'),
(8, 1, 'Resolved', 'Missed collection report has been resolved', 'IN_APP', 'SENT')
OVERRIDING SYSTEM VALUE;

INSERT INTO audit_logs (actor, action, entity_type, entity_id, details, ip_address) VALUES
('system', 'SEED', 'SYSTEM', 'V2', '{"source":"synthetic-seed"}'::jsonb, '127.0.0.1')
OVERRIDING SYSTEM VALUE;

SELECT setval(pg_get_serial_sequence('organizations','id'), 1, true);
SELECT setval(pg_get_serial_sequence('departments','id'), 5, true);
SELECT setval(pg_get_serial_sequence('users','id'), 9, true);
SELECT setval(pg_get_serial_sequence('citizens','id'), 5, true);
SELECT setval(pg_get_serial_sequence('request_categories','id'), 8, true);
SELECT setval(pg_get_serial_sequence('service_requests','id'), 5, true);
SELECT setval(pg_get_serial_sequence('road_assets','id'), 3, true);
SELECT setval(pg_get_serial_sequence('infrastructure_assets','id'), 2, true);
SELECT setval(pg_get_serial_sequence('maintenance_tasks','id'), 2, true);
SELECT setval(pg_get_serial_sequence('contractors','id'), 2, true);
SELECT setval(pg_get_serial_sequence('waste_collection_schedules','id'), 2, true);
SELECT setval(pg_get_serial_sequence('waste_collection_records','id'), 2, true);
SELECT setval(pg_get_serial_sequence('water_assets','id'), 3, true);
SELECT setval(pg_get_serial_sequence('streetlight_assets','id'), 3, true);
SELECT setval(pg_get_serial_sequence('iot_devices','id'), 3, true);
SELECT setval(pg_get_serial_sequence('response_teams','id'), 2, true);
SELECT setval(pg_get_serial_sequence('emergency_incidents','id'), 2, true);
SELECT setval(pg_get_serial_sequence('municipal_budgets','id'), 4, true);
SELECT setval(pg_get_serial_sequence('municipal_projects','id'), 2, true);
