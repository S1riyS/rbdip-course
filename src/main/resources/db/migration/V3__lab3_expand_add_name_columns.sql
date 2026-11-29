-- ЛР3 expand: добавляем новые колонки, full_name пока остаётся для старых читателей.
ALTER TABLE customers
    ADD COLUMN first_name VARCHAR(255),
    ADD COLUMN last_name VARCHAR(255);