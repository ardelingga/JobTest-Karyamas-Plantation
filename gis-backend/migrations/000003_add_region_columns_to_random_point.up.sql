-- Add region columns (provinsi/kabupaten/kecamatan/desa) to random_point for fast CQL_FILTER support.
-- Values are populated via spatial join with desa_kalimantan (ST_Within).
-- Without these columns, filtering would require a slow cross-layer spatial predicate per WMS tile request.

ALTER TABLE random_point
    ADD COLUMN IF NOT EXISTS wadmpr VARCHAR(50),
    ADD COLUMN IF NOT EXISTS wadmkk VARCHAR(50),
    ADD COLUMN IF NOT EXISTS wadmkc VARCHAR(50),
    ADD COLUMN IF NOT EXISTS wadmkd VARCHAR(50);

UPDATE random_point rp
SET
    wadmpr = dk.wadmpr,
    wadmkk = dk.wadmkk,
    wadmkc = dk.wadmkc,
    wadmkd = dk.wadmkd
FROM desa_kalimantan dk
WHERE ST_Within(rp.geom, dk.geom);

CREATE INDEX IF NOT EXISTS idx_random_point_wadmpr ON random_point (wadmpr);
CREATE INDEX IF NOT EXISTS idx_random_point_wadmkk ON random_point (wadmkk);
CREATE INDEX IF NOT EXISTS idx_random_point_wadmkc ON random_point (wadmkc);
CREATE INDEX IF NOT EXISTS idx_random_point_wadmkd ON random_point (wadmkd);
