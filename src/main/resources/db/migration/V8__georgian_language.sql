-- Georgian (ka) translations for catalog content. Empty values fall back to Russian, then English.
ALTER TABLE category ADD COLUMN name_ka VARCHAR(255);
ALTER TABLE product ADD COLUMN name_ka VARCHAR(255);
ALTER TABLE product ADD COLUMN short_ka VARCHAR(1000);
ALTER TABLE product ADD COLUMN desc_ka VARCHAR(8000);
ALTER TABLE product_specs ADD COLUMN ka VARCHAR(255);
