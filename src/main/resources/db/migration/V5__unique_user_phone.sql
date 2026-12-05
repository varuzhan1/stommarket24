-- One account per phone number, enforced by the database (two parallel sign-ups with the same number:
-- exactly one INSERT succeeds). Phones are stored normalised: "+" followed by 8..15 digits.

-- 1) Normalise what is already there ("+374 (91) 12-34-56" -> "+37491123456"); drop values that are not phone numbers.
-- (plain REPLACE so the same SQL runs on PostgreSQL and on H2 in tests)
UPDATE app_user SET phone = CONCAT('+', REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(phone, '+', ''), ' ', ''), '-', ''), '(', ''), ')', ''), '.', ''))
WHERE phone IS NOT NULL;
UPDATE app_user SET phone = NULL WHERE phone IS NOT NULL AND (LENGTH(phone) < 9 OR LENGTH(phone) > 16);

-- 2) Old duplicates: the number stays with the account that confirmed it, otherwise with the oldest account.
UPDATE app_user SET phone = NULL
WHERE phone IS NOT NULL
  AND id <> (SELECT x.id FROM app_user x WHERE x.phone = app_user.phone
             ORDER BY CASE WHEN x.status = 'VERIFIED' THEN 0 ELSE 1 END, x.id LIMIT 1);
UPDATE app_user SET status = 'NEW', phone_verified_at = NULL WHERE phone IS NULL AND status = 'VERIFIED';

-- 3) The constraint itself (NULLs are allowed and don't collide).
ALTER TABLE app_user ADD CONSTRAINT ux_app_user_phone UNIQUE (phone);
