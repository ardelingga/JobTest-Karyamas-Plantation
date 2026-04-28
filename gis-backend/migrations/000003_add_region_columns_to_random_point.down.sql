DROP INDEX IF EXISTS idx_random_point_wadmkd;
DROP INDEX IF EXISTS idx_random_point_wadmkc;
DROP INDEX IF EXISTS idx_random_point_wadmkk;
DROP INDEX IF EXISTS idx_random_point_wadmpr;

ALTER TABLE random_point
    DROP COLUMN IF EXISTS wadmkd,
    DROP COLUMN IF EXISTS wadmkc,
    DROP COLUMN IF EXISTS wadmkk,
    DROP COLUMN IF EXISTS wadmpr;
