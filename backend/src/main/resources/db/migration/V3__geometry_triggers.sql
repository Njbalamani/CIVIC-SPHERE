CREATE OR REPLACE FUNCTION civicsphere_set_geom() RETURNS trigger AS $$
BEGIN
    IF NEW.latitude IS NOT NULL AND NEW.longitude IS NOT NULL THEN
        NEW.geom := ST_SetSRID(ST_MakePoint(NEW.longitude, NEW.latitude), 4326);
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_citizens_geom ON citizens;
CREATE TRIGGER trg_citizens_geom BEFORE INSERT OR UPDATE OF latitude, longitude ON citizens
FOR EACH ROW EXECUTE FUNCTION civicsphere_set_geom();

DROP TRIGGER IF EXISTS trg_service_requests_geom ON service_requests;
CREATE TRIGGER trg_service_requests_geom BEFORE INSERT OR UPDATE OF latitude, longitude ON service_requests
FOR EACH ROW EXECUTE FUNCTION civicsphere_set_geom();

DROP TRIGGER IF EXISTS trg_roads_geom ON road_assets;
CREATE TRIGGER trg_roads_geom BEFORE INSERT OR UPDATE OF latitude, longitude ON road_assets
FOR EACH ROW EXECUTE FUNCTION civicsphere_set_geom();

DROP TRIGGER IF EXISTS trg_infrastructure_geom ON infrastructure_assets;
CREATE TRIGGER trg_infrastructure_geom BEFORE INSERT OR UPDATE OF latitude, longitude ON infrastructure_assets
FOR EACH ROW EXECUTE FUNCTION civicsphere_set_geom();

DROP TRIGGER IF EXISTS trg_maintenance_geom ON maintenance_tasks;
CREATE TRIGGER trg_maintenance_geom BEFORE INSERT OR UPDATE OF latitude, longitude ON maintenance_tasks
FOR EACH ROW EXECUTE FUNCTION civicsphere_set_geom();

DROP TRIGGER IF EXISTS trg_waste_records_geom ON waste_collection_records;
CREATE TRIGGER trg_waste_records_geom BEFORE INSERT OR UPDATE OF latitude, longitude ON waste_collection_records
FOR EACH ROW EXECUTE FUNCTION civicsphere_set_geom();

DROP TRIGGER IF EXISTS trg_water_assets_geom ON water_assets;
CREATE TRIGGER trg_water_assets_geom BEFORE INSERT OR UPDATE OF latitude, longitude ON water_assets
FOR EACH ROW EXECUTE FUNCTION civicsphere_set_geom();

DROP TRIGGER IF EXISTS trg_streetlights_geom ON streetlight_assets;
CREATE TRIGGER trg_streetlights_geom BEFORE INSERT OR UPDATE OF latitude, longitude ON streetlight_assets
FOR EACH ROW EXECUTE FUNCTION civicsphere_set_geom();

DROP TRIGGER IF EXISTS trg_devices_geom ON iot_devices;
CREATE TRIGGER trg_devices_geom BEFORE INSERT OR UPDATE OF latitude, longitude ON iot_devices
FOR EACH ROW EXECUTE FUNCTION civicsphere_set_geom();

DROP TRIGGER IF EXISTS trg_incidents_geom ON emergency_incidents;
CREATE TRIGGER trg_incidents_geom BEFORE INSERT OR UPDATE OF latitude, longitude ON emergency_incidents
FOR EACH ROW EXECUTE FUNCTION civicsphere_set_geom();
