ALTER TABLE service_categories
    ADD COLUMN is_visible BOOLEAN DEFAULT TRUE;

ALTER TABLE subservices
    ADD COLUMN is_visible BOOLEAN DEFAULT TRUE;

UPDATE service_categories
SET is_visible = true
WHERE is_visible IS NULL;

UPDATE subservices
SET is_visible = true
WHERE is_visible IS NULL;