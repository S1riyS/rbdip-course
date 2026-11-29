-- ЛР3 backfill: заполняем first_name/last_name из full_name (фамилия — первое слово).
UPDATE customers
SET
    last_name = split_part(trim(full_name), ' ', 1),
    first_name = CASE
        WHEN position(' ' in trim(full_name)) > 0 THEN
            trim(substring(trim(full_name) FROM position(' ' IN trim(full_name)) + 1))
        ELSE
            split_part(trim(full_name), ' ', 1)
    END
WHERE full_name IS NOT NULL;