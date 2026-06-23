ALTER TABLE bars
    ADD COLUMN opens_at TIME,
    ADD COLUMN closes_at TIME;

UPDATE bars
SET opens_at = TRIM(SPLIT_PART(opening_hours, '-', 1))::TIME,
    closes_at = TRIM(SPLIT_PART(opening_hours, '-', 2))::TIME
WHERE opening_hours IS NOT NULL
  AND opening_hours LIKE '%-%';

ALTER TABLE bars
DROP
COLUMN opening_hours;
