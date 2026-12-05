-- Optional clinic details in the customer's profile. They are only defaults for checkout:
-- every order keeps its own copy (orders.clinic / orders.address), so editing them for one order
-- never changes the profile, and editing the profile never changes past orders.
ALTER TABLE app_user ADD COLUMN clinic_name VARCHAR(120);
ALTER TABLE app_user ADD COLUMN clinic_address VARCHAR(300);
