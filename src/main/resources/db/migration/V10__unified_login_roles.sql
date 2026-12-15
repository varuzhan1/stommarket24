-- One account system for everybody (role-based access control).
-- Admins used to live in their own admin_user table with their own sign-in page. Now every account is an app_user
-- and extra rights are roles: app_user_role holds them (today only ADMIN). An admin is a normal store user as well.

CREATE TABLE app_user_role (
    user_id BIGINT      NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    role    VARCHAR(32) NOT NULL CHECK (role IN ('ADMIN')),
    CONSTRAINT pk_app_user_role PRIMARY KEY (user_id, role)
);

-- Existing admins become store users with the same login and password hash (so "admin" / "admin" keeps working).
INSERT INTO app_user (email, password_hash, name, phone, account_type, created_at, status)
SELECT LOWER(a.email), a.password_hash, 'Администратор', NULL, 'CUSTOMER', CURRENT_TIMESTAMP, 'NEW'
FROM admin_user a
WHERE NOT EXISTS (SELECT 1 FROM app_user u WHERE LOWER(u.email) = LOWER(a.email));

INSERT INTO app_user_role (user_id, role)
SELECT u.id, 'ADMIN'
FROM app_user u
WHERE LOWER(u.email) IN (SELECT LOWER(a.email) FROM admin_user a);

DROP TABLE admin_user;
