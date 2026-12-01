# GIS Integration Guide

## Coordinate reference system

CIVIC-SPHERE stores point geometry in EPSG:4326 (WGS84 longitude/latitude). Application coordinates are represented as `latitude` and `longitude`; database triggers populate the companion `geom` column as `geometry(Point,4326)`.

## Schema features

- `V1__initial_schema.sql` creates geometry columns and GiST indexes.
- `V3__geometry_triggers.sql` keeps `geom` synchronized when latitude/longitude changes.
- Tables with location include citizens, service requests, road assets, infrastructure assets, water assets, streetlight assets, IoT telemetry and emergency incidents.

## Nearby query

`GET /api/v1/gis/nearby` accepts:

| Parameter | Meaning |
|---|---|
| `latitude` | WGS84 latitude |
| `longitude` | WGS84 longitude |
| `radiusMeters` | Search radius in meters |
| `type` | Optional feature type filter |

Example:

```bash
curl -H "Authorization: Bearer $TOKEN" \
  'http://localhost:8080/api/v1/gis/nearby?latitude=37.7749&longitude=-122.4194&radiusMeters=2000&type=roads'
```

The backend uses PostGIS geography-aware predicates so distances are measured in meters rather than degrees:

```sql
ST_DWithin(
  geom::geography,
  ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography,
  :radiusMeters
)
```

## Map UI

The React SPA uses Leaflet with OpenStreetMap tiles. Map pages include:

- City command center asset overview
- Service request locations
- Road and infrastructure assets
- Water assets and telemetry
- Streetlights and IoT devices
- Emergency incidents
- Dedicated GIS analytics page

Recently opened maps remember their view only in browser state; no real address database is queried.

## Recommended ingestion pattern

When importing external or additional synthetic spatial data:

1. Validate coordinates are within `-90..90` latitude and `-180..180` longitude.
2. Insert longitude first, latitude second into `ST_MakePoint`.
3. Let triggers populate `geom`, or explicitly call `CIVIC-SPHERE_set_geom()`.
4. Verify with `ST_IsValid(geom)` and `ST_SRID(geom) = 4326`.
5. Refresh analytical views if materialized views are added.

## Troubleshooting

- Empty nearby results: verify radius units and that the feature type is indexed.
- Wrong locations: check longitude/latitude ordering.
- Slow queries: confirm GiST indexes exist and avoid wrapping `geom` in non-indexable expressions on the indexed side.
- Trigger not firing: confirm `V3__geometry_triggers.sql` ran through Flyway.

## Boundaries

All map features bundled with the repository are synthetic. Leaflet tiles and coordinates are for demonstration; no authoritative cadastral, utility, emergency or government feed is connected.
