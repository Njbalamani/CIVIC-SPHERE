package com.civicsphere.service;

import com.civicsphere.common.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class GisService {
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    public List<Map<String, Object>> nearby(double latitude, double longitude, int radiusMeters, String layer) {
        String table = switch (layer == null ? "ALL" : layer.toUpperCase()) {
            case "ROADS" -> "road_assets";
            case "INFRASTRUCTURE" -> "infrastructure_assets";
            case "REQUESTS" -> "service_requests";
            case "MAINTENANCE" -> "maintenance_tasks";
            case "WASTE" -> "waste_collection_records";
            case "WATER" -> "water_assets";
            case "STREETLIGHTS" -> "streetlight_assets";
            case "DEVICES" -> "iot_devices";
            case "INCIDENTS" -> "emergency_incidents";
            case "ALL" -> null;
            default -> throw ApiException.badRequest("Unknown GIS layer");
        };
        if (table != null) return queryLayer(table, latitude, longitude, radiusMeters);
        List<Map<String, Object>> all = new java.util.ArrayList<>();
        for (String t : List.of("road_assets", "infrastructure_assets", "service_requests", "maintenance_tasks",
                "waste_collection_records", "water_assets", "streetlight_assets", "iot_devices", "emergency_incidents")) {
            all.addAll(queryLayer(t, latitude, longitude, radiusMeters));
        }
        return all;
    }

    private List<Map<String, Object>> queryLayer(String table, double latitude, double longitude, int radiusMeters) {
        String label = switch (table) {
            case "road_assets", "infrastructure_assets", "water_assets", "iot_devices" -> "name";
            case "service_requests", "maintenance_tasks", "emergency_incidents" -> "title";
            case "waste_collection_records" -> "route_code";
            case "streetlight_assets" -> "location_description";
            default -> "id::text";
        };
        String sql = "select id, latitude, longitude, ST_Distance(geom::geography, ST_SetSRID(ST_MakePoint(?,?),4326)::geography) as distance_meters, " +
                label + " as label, '" + table + "' as layer from " + table + " " +
                "where geom is not null and ST_DWithin(geom::geography, ST_SetSRID(ST_MakePoint(?,?),4326)::geography, ?) " +
                "order by distance_meters asc limit 200";
        return jdbcTemplate.queryForList(sql, longitude, latitude, longitude, latitude, radiusMeters);
    }

    public Map<String, Object> analytics() {
        Map<String, Object> result = new java.util.LinkedHashMap<>();
        result.put("layerCounts", jdbcTemplate.queryForList(
                "select 'roads' as layer, count(*) as total from road_assets " +
                "union all select 'requests', count(*) from service_requests " +
                "union all select 'water', count(*) from water_assets " +
                "union all select 'streetlights', count(*) from streetlight_assets " +
                "union all select 'incidents', count(*) from emergency_incidents"));
        result.put("departmentServiceAreas", jdbcTemplate.queryForList(
                "select d.name, ST_Area(d.service_area_geom::geography) / 1000000 as area_km2 from departments d where d.service_area_geom is not null"));
        result.put("provider", System.getenv("VITE_MAP_TILE_URL") == null ? "OpenStreetMap" : "Configured tile provider");
        return result;
    }
}
