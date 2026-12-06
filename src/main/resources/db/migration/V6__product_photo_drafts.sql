-- Product photo processing with admin approval.
-- image_original:          the uploaded source of the published photo (kept untouched).
-- pending_image(_original): a processed photo waiting for the admin's decision, and its source.
--                           Never shown on the site until the admin accepts it.
ALTER TABLE product ADD COLUMN image_original VARCHAR(500);
ALTER TABLE product ADD COLUMN pending_image VARCHAR(500);
ALTER TABLE product ADD COLUMN pending_image_original VARCHAR(500);
ALTER TABLE product ADD COLUMN pending_image_at TIMESTAMP;
