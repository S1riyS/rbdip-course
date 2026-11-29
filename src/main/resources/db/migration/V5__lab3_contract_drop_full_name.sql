-- ЛР3 contract: переходим только на first_name/last_name.
ALTER TABLE customers
    ALTER COLUMN first_name SET NOT NULL;

ALTER TABLE customers
    DROP COLUMN full_name;