package com.civicsphere.geospatial;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@EnabledIfSystemProperty(named = "civicsphere.integration", matches = "true")
class PostGisIntegrationTest {
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgis/postgis:16-3.4")
            .withDatabaseName("civicsphere_test")
            .withUsername("civicsphere")
            .withPassword("civicsphere");

    @Test
    void postgisSupportsNearbyQueries() {
        DriverManagerDataSource ds = new DriverManagerDataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        JdbcTemplate jdbc = new JdbcTemplate(ds);
        jdbc.execute("CREATE EXTENSION IF NOT EXISTS postgis");
        jdbc.execute("CREATE TABLE IF NOT EXISTS test_assets (id bigserial primary key, name text, geom geometry(Point,4326))");
        jdbc.update("INSERT INTO test_assets(name, geom) VALUES (?, ST_SetSRID(ST_MakePoint(?,?),4326))", "Cedar", -122.4194, 37.7749);
        Map<String, Object> row = jdbc.queryForMap("select name, ST_Distance(geom::geography, ST_SetSRID(ST_MakePoint(?,?),4326)::geography) as distance from test_assets where ST_DWithin(geom::geography, ST_SetSRID(ST_MakePoint(?,?),4326)::geography, 1000)", -122.4194, 37.7749, -122.4194, 37.7749);
        assertThat(row.get("name")).isEqualTo("Cedar");
        assertThat(((Number) row.get("distance")).doubleValue()).isLessThan(1.0);
    }
}
