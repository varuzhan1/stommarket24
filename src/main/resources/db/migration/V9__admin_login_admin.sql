-- The owner asked for the admin panel login to be "admin" with password "admin" (December 2026).
-- Applies to the existing admin account; a fresh database gets its admin from ADMIN_EMAIL/ADMIN_PASSWORD (DataSeeder).
UPDATE admin_user
SET email = 'admin',
    password_hash = '$2a$10$kK0sC38IJd4S5ZKU18gqoeL1aWjNnWxGqz6Ak7WzUi8YkPK4Rj04C'
WHERE id = (SELECT MIN(id) FROM admin_user);
