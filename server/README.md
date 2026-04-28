# GIS Server — Geospatial Infrastructure

A fully automated geospatial server stack that spins up a complete GIS infrastructure with a single command. Built for the **Karyamas Plantation Job Test** project.

## Stack

| Service | Technology | Port |
|---|---|---|
| Spatial Database | PostgreSQL 15 + PostGIS 3.3 | `5432` |
| Map Server | GeoServer 2.25.2 | `8080` |

---

## Prerequisites

Make sure the following are installed on your machine:

- [Docker](https://docs.docker.com/get-docker/) `>= 24.x`
- [Docker Compose](https://docs.docker.com/compose/install/) `>= 2.x` (included in Docker Desktop)

Verify installation:
```bash
docker --version
docker compose version
```

---

## Project Structure

```
server/
├── docker-compose.yml              # Main entry point — run this
├── dataset/                        # Spatial data source (Shapefiles)
│   ├── desa_kalimantan.*           # Village polygons — Kalimantan
│   └── random_point.*              # Random facility points
├── pg-postgis/
│   ├── Dockerfile                  # Custom PostGIS image with shp2pgsql
│   └── initdb/
│       └── 20_import_shapefiles.sh # Auto-import script (runs on first startup)
└── geoserver/
    └── configure/
        └── setup_geoserver.py      # Auto-publish GeoServer layers via REST API
```

---

## Quick Start

> **Everything is automated.** Run the command below and the entire stack — database, data import, and GeoServer layer publishing — will be ready without any manual configuration.

### 1. Clone the Repository

```bash
git clone https://gitlab.com/karyamas-plantation-projects/job-test/server-gis.git
cd server-gis
```

### 2. Start the Stack

Run this **once** from the root `server/` directory:

```bash
docker compose up -d --build
```

> The `--build` flag is required on the **first run** to build the custom PostGIS image.
> On subsequent runs (when the image is already built), you can simply use:
> ```bash
> docker compose up -d
> ```

### 3. Wait for Initialization (~3–4 minutes on first run)

The startup sequence is fully automated:

```
[1/3] db (PostgreSQL + PostGIS)     ~10 seconds
       └── Installs PostGIS extension
       └── Imports all Shapefiles via shp2pgsql

[2/3] geoserver                     ~2–3 minutes
       └── Starts GeoServer web server

[3/3] geoserver-config (one-shot)   ~5 seconds
       └── Creates workspace: jobtest_workspace
       └── Creates PostGIS datastore
       └── Publishes all layers automatically
```

Monitor progress in real time:

```bash
# Watch the full startup sequence
docker compose logs -f

# Watch only the GeoServer auto-config (final step)
docker compose logs -f geoserver-config
```

A successful startup looks like this:

```
[DONE] Import complete: 2 succeeded, 0 failed.
[WORKSPACE] Created successfully.
[DATASTORE] Created successfully.
[LAYER] 'desa_kalimantan' published successfully.
[LAYER] 'random_point' published successfully.
[DONE] GeoServer setup complete!
```

---

## Accessing the Services

### GeoServer Web UI
```
URL      : http://localhost:8080/geoserver/web/
Username : admin
Password : geoserver
```

### WMS Endpoint (for map clients & QGIS)
```
http://localhost:8080/geoserver/jobtest_workspace/wms
```

### WFS Endpoint (for vector data)
```
http://localhost:8080/geoserver/jobtest_workspace/wfs
```

### PostgreSQL / PostGIS Database
```
Host     : localhost
Port     : 5432
Database : jobtest_gis_db
Username : jobtest_gis_db_user
Password : 123321
```

---

## Published Layers

The following layers are automatically published to GeoServer on first startup:

| Layer Name | Source Table | Geometry | EPSG |
|---|---|---|---|
| `desa_kalimantan` | `public.desa_kalimantan` | MultiPolygon | 4326 |
| `random_point` | `public.random_point` | MultiPoint | 4326 |

Access them via:
- **GeoServer Layers menu** → `http://localhost:8080/geoserver/web/`
- **WMS/WFS** using workspace prefix: `jobtest_workspace:desa_kalimantan`

---

## Connecting from QGIS

1. Open QGIS → **Layer** → **Add Layer** → **Add WMS/WMTS Layer**
2. Click **New** and enter:
   - Name: `GeoServer Jobtest`
   - URL: `http://localhost:8080/geoserver/jobtest_workspace/wms`
3. Click **Connect** → select the layer → **Add**

---

## Verifying the Setup

After startup, run these commands to verify everything is working:

```bash
# 1. Check all containers are running
docker compose ps

# 2. Verify database tables were imported successfully
docker exec pg_postgis_jobtest psql -U jobtest_gis_db_user -d jobtest_gis_db -c "\dt"

# 3. Verify GeoServer layers were published
curl -s -u admin:geoserver \
  "http://localhost:8080/geoserver/rest/workspaces/jobtest_workspace/layers.json" \
  | python3 -m json.tool
```

---

## Stopping the Stack

```bash
# Stop containers (preserves all data)
docker compose down

# Stop and DELETE all data (full reset)
docker compose down -v
```

> ⚠️ **Warning:** Using `-v` permanently deletes the database and GeoServer configuration.
> On the next `docker compose up --build`, everything will be re-created from scratch automatically.

---

## How It Works (Under the Hood)

### PostGIS — Auto Import

The `postgis/postgis` base image automatically executes all scripts inside `/docker-entrypoint-initdb.d/` **only once** (when the data volume is empty). Scripts run in alphabetical order:

| Script | Prefix | Source | Purpose |
|---|---|---|---|
| `10_postgis.sh` | `10_` | Built into base image | `CREATE EXTENSION postgis` |
| `20_import_shapefiles.sh` | `20_` | Our custom script (via `COPY` in Dockerfile) | Import all `.shp` files via `shp2pgsql` |

> **Why prefix `20_`?**
> Scripts run alphabetically. Our script must run **after** `10_postgis.sh` (which installs the PostGIS functions). Using `20_` ensures the correct order.

### GeoServer — Auto Configure

The `geoserver-config` service is a **one-shot Python container** that:
1. Polls the GeoServer REST API until GeoServer is ready
2. Creates a workspace (`jobtest_workspace`)
3. Creates a PostGIS datastore (connected to the `db` container)
4. Publishes each PostGIS table as a GeoServer layer

All via the **GeoServer REST API** — no manual Web UI interaction needed.

---

## Troubleshooting

**Problem:** `docker compose up` fails at `pg_postgis_jobtest` with "unhealthy"

**Solution:** Check database logs:
```bash
docker compose logs db
```

---

**Problem:** GeoServer layers not published (HTTP 500 in geoserver-config logs)

**Solution:** Verify tables exist in the database first:
```bash
docker exec pg_postgis_jobtest psql -U jobtest_gis_db_user -d jobtest_gis_db -c "\dt"
```
If empty, do a full reset: `docker compose down -v && docker compose up -d --build`

---

**Problem:** GeoServer Web UI not accessible after 5 minutes

**Solution:** Check GeoServer logs:
```bash
docker compose logs geoserver
```
