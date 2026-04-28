#!/bin/bash
# =============================================================================
# 20_import_shapefiles.sh
# Auto-import all Shapefiles from /dataset into the PostGIS database.
#
# IMPORTANT — Naming Convention:
#   The postgis/postgis Docker image ships its own init script named
#   '10_postgis.sh' which installs the PostGIS extension into the database.
#   Scripts in /docker-entrypoint-initdb.d/ are executed alphabetically,
#   so this script MUST be named with a prefix > 10 (e.g. 20_) to ensure
#   PostGIS is installed before we attempt any geometry imports.
#
# This script is automatically executed on first container startup
# (only when the pgdata volume is empty).
# =============================================================================

echo "============================================================"
echo " [INIT] Starting Shapefile auto-import into PostGIS..."
echo "============================================================"

DB_NAME="${POSTGRES_DB}"
DB_USER="${POSTGRES_USER}"
DATASET_DIR="/dataset"

# -------------------------------------------------------------------
# Verify that shp2pgsql is available in PATH
# -------------------------------------------------------------------
if ! command -v shp2pgsql &> /dev/null; then
  echo "[ERROR] 'shp2pgsql' command not found. Is PostGIS properly installed?"
  exit 1
fi
echo " [OK]   shp2pgsql is available: $(which shp2pgsql)"

# -------------------------------------------------------------------
# Verify that the dataset directory is mounted and accessible
# -------------------------------------------------------------------
if [ ! -d "$DATASET_DIR" ]; then
  echo "[ERROR] Dataset directory not found: $DATASET_DIR"
  echo "        Make sure the './dataset' volume is mounted in docker-compose.yml"
  exit 1
fi
echo " [OK]   Dataset directory found: $DATASET_DIR"
echo " [INFO] Shapefiles: $(ls $DATASET_DIR/*.shp 2>/dev/null | tr '\n' ' ')"
echo ""

# -------------------------------------------------------------------
# List of shapefiles to import.
# Format: "filename_without_extension:target_table_name:srid"
# -------------------------------------------------------------------
SHAPEFILES=(
  "desa_kalimantan:desa_kalimantan:4326"
  "random_point:random_point:4326"
)

IMPORT_SUCCESS=0
IMPORT_FAILED=0

for entry in "${SHAPEFILES[@]}"; do
  SHP_NAME=$(echo "$entry" | cut -d':' -f1)
  TABLE_NAME=$(echo "$entry" | cut -d':' -f2)
  SRID=$(echo "$entry" | cut -d':' -f3)
  SHP_FILE="${DATASET_DIR}/${SHP_NAME}.shp"

  echo "------------------------------------------------------------"
  echo " [IMPORT] $SHP_NAME → table: public.$TABLE_NAME (SRID: $SRID)"
  echo "------------------------------------------------------------"

  if [ ! -f "$SHP_FILE" ]; then
    echo " [WARN]  File not found, skipping: $SHP_FILE"
    IMPORT_FAILED=$((IMPORT_FAILED + 1))
    continue
  fi
  echo " [OK]   File exists: $SHP_FILE ($(du -sh "$SHP_FILE" | cut -f1))"

  # Use shp2pgsql to convert shapefile to SQL and pipe directly to psql.
  # Flags:
  #   -s <srid>  → Assign the given SRID to the geometry column
  #   -I         → Create a spatial GiST index on the geometry column
  #   -c         → Create table mode (safe for PostGIS 3.x, avoids deprecated
  #                DropGeometryColumn() which was removed in PostGIS 3.0)
  echo " [INFO] Running shp2pgsql | psql ..."
  shp2pgsql -s "$SRID" -I -c "$SHP_FILE" "public.$TABLE_NAME" \
    | psql -U "$DB_USER" -d "$DB_NAME" -v ON_ERROR_STOP=1 2>&1

  PSQL_EXIT="${PIPESTATUS[1]}"

  if [ "$PSQL_EXIT" -eq 0 ]; then
    echo " [OK]   '$TABLE_NAME' imported successfully."
    IMPORT_SUCCESS=$((IMPORT_SUCCESS + 1))
  else
    echo " [ERROR] Import of '$TABLE_NAME' FAILED (psql exit code: $PSQL_EXIT)"
    IMPORT_FAILED=$((IMPORT_FAILED + 1))
  fi

  echo ""
done

echo "============================================================"
echo " [DONE] Import complete: $IMPORT_SUCCESS succeeded, $IMPORT_FAILED failed."
echo " [INFO] Tables now in database '$DB_NAME':"
psql -U "$DB_USER" -d "$DB_NAME" -c "\dt public.*"
echo "============================================================"
