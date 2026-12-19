-- Push notifications groundwork (December 2026): the same table serves iOS and Android, both through Firebase Cloud Messaging.
-- An app registers its FCM token after sign-in; nothing is sent until FCM credentials are configured on the server.
CREATE TABLE push_device (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT       NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    token      VARCHAR(512) NOT NULL,
    platform   VARCHAR(16)  NOT NULL CHECK (platform IN ('ios', 'android', 'web')),
    lang       VARCHAR(8),
    created_at TIMESTAMP    NOT NULL DEFAULT now(),
    CONSTRAINT ux_push_device_token UNIQUE (token)
);
CREATE INDEX ix_push_device_user ON push_device (user_id);
