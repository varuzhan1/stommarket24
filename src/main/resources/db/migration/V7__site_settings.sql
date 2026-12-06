-- Simple key/value site settings that the admin can change without a release.
-- soon_notice: show the "site is in test mode, full launch soon" banner on every storefront page.
CREATE TABLE site_setting (
    setting_key   VARCHAR(100) PRIMARY KEY,
    setting_value VARCHAR(2000) NOT NULL
);
INSERT INTO site_setting (setting_key, setting_value) VALUES ('soon_notice', 'true');
