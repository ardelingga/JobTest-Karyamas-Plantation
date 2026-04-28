# =============================================================================
# Dockerfile — Custom PostGIS image with shapefile import tools
# =============================================================================
# Extends the official postgis/postgis image and:
#   1. Installs the 'postgis' OS package which provides CLI tools:
#      - shp2pgsql  : Import Shapefiles into PostGIS
#      - pgsql2shp  : Export PostGIS tables to Shapefiles
#   2. COPYs our import script directly into the image so it coexists
#      with the base image's own '10_postgis.sh' init script.
#
# WHY COPY instead of a volume mount?
#   The base postgis/postgis image ships a critical init script:
#     /docker-entrypoint-initdb.d/10_postgis.sh
#   This script installs the PostGIS extension into the database.
#   If we MOUNT a volume to /docker-entrypoint-initdb.d/, Docker replaces
#   the ENTIRE directory — hiding 10_postgis.sh and preventing PostGIS from
#   being installed. COPYing our script preserves both scripts.
#
# Init script execution order (alphabetical):
#   10_postgis.sh           ← from base image: CREATE EXTENSION postgis
#   20_import_shapefiles.sh ← our script: shp2pgsql import
# =============================================================================

FROM postgis/postgis:15-3.3

# Install PostGIS CLI tools (not included in the base server-only image)
RUN apt-get update \
    && apt-get install -y --no-install-recommends postgis \
    && rm -rf /var/lib/apt/lists/*

# Copy the shapefile import script into the Docker entrypoint directory.
# Prefix 20_ ensures it runs AFTER 10_postgis.sh (PostGIS extension install).
COPY ./initdb/20_import_shapefiles.sh /docker-entrypoint-initdb.d/20_import_shapefiles.sh
COPY ./initdb/30_add_region_columns.sh /docker-entrypoint-initdb.d/30_add_region_columns.sh
RUN chmod +x /docker-entrypoint-initdb.d/20_import_shapefiles.sh \
             /docker-entrypoint-initdb.d/30_add_region_columns.sh
