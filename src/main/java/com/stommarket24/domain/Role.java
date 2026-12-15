package com.stommarket24.domain;

/**
 * Extra rights an account can hold on top of being a store user (stored in app_user_role).
 * Every signed-in account is ROLE_USER; ROLE_CLINIC_OWNER follows the account type; these come from the database.
 */
public enum Role {
    /** Full access to the admin panel and /api/v1/admin/**. */
    ADMIN
}
