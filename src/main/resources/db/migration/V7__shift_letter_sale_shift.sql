-- V7: Add shift letter to cash_sessions and shift_id FK to sales
ALTER TABLE cash_sessions ADD COLUMN IF NOT EXISTS shift_letter VARCHAR(5);
ALTER TABLE sales ADD COLUMN IF NOT EXISTS shift_id BIGINT;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE constraint_name = 'fk_sales_shift'
          AND table_name = 'sales'
    ) THEN
        ALTER TABLE sales ADD CONSTRAINT fk_sales_shift
            FOREIGN KEY (shift_id) REFERENCES cash_sessions(id);
    END IF;
END $$;

-- Assign letters to existing shifts (A, B, C... wraps after Z)
WITH ranked AS (
    SELECT id, ((ROW_NUMBER() OVER (ORDER BY opened_at, id)) - 1) AS rn
    FROM cash_sessions
)
UPDATE cash_sessions cs
SET shift_letter = CHR(65 + CAST(ranked.rn % 26 AS INT))
FROM ranked
WHERE cs.id = ranked.id AND cs.shift_letter IS NULL;
