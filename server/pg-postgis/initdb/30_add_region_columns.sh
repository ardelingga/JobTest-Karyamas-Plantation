#!/bin/bash
# =============================================================================
# 30_add_region_columns.sh
# Enrich random_point with region columns (provinsi/kabupaten/kecamatan/desa)
# via spatial join against desa_kalimantan, then create indexes for fast WMS
# CQL_FILTER queries.
#
# Runs AFTER 20_import_shapefiles.sh (alphabetical order).
# Without these columns, filtering random_point by kabupaten/kecamatan/desa
# would require a slow cross-layer spatial predicate on every WMS tile request.
# =============================================================================

echo "============================================================"
echo " [INIT] Adding region columns to random_point via spatial join..."
echo "============================================================"

DB_NAME="${POSTGRES_DB}"
DB_USER="${POSTGRES_USER}"

psql -U "$DB_USER" -d "$DB_NAME" -v ON_ERROR_STOP=1 << 'SQL'

-- Add region columns (provinsi / kabupaten / kecamatan / desa)
ALTER TABLE random_point
    ADD COLUMN IF NOT EXISTS wadmpr VARCHAR(50),
    ADD COLUMN IF NOT EXISTS wadmkk VARCHAR(50),
    ADD COLUMN IF NOT EXISTS wadmkc VARCHAR(50),
    ADD COLUMN IF NOT EXISTS wadmkd VARCHAR(50);

-- Populate via spatial join: assign each point the region of the desa it falls within
UPDATE random_point rp
SET
    wadmpr = dk.wadmpr,
    wadmkk = dk.wadmkk,
    wadmkc = dk.wadmkc,
    wadmkd = dk.wadmkd
FROM desa_kalimantan dk
WHERE ST_Within(rp.geom, dk.geom);

-- Create indexes for fast CQL_FILTER queries from GeoServer
CREATE INDEX IF NOT EXISTS idx_random_point_wadmpr ON random_point (wadmpr);
CREATE INDEX IF NOT EXISTS idx_random_point_wadmkk ON random_point (wadmkk);
CREATE INDEX IF NOT EXISTS idx_random_point_wadmkc ON random_point (wadmkc);
CREATE INDEX IF NOT EXISTS idx_random_point_wadmkd ON random_point (wadmkd);
CREATE INDEX IF NOT EXISTS idx_random_point_legenda ON random_point (legenda);

SQL

PSQL_EXIT=$?

if [ "$PSQL_EXIT" -eq 0 ]; then
    echo " [OK]   Region columns added and indexed successfully."
    psql -U "$DB_USER" -d "$DB_NAME" -c "
        SELECT wadmkk, COUNT(*) as points
        FROM random_point
        WHERE wadmkk IS NOT NULL
        GROUP BY wadmkk
        ORDER BY points DESC
        LIMIT 5;
    "
else
    echo " [ERROR] Failed to add region columns (exit code: $PSQL_EXIT)"
    exit 1
fi

echo "============================================================"
echo " [DONE] random_point enrichment complete."
echo "============================================================"
