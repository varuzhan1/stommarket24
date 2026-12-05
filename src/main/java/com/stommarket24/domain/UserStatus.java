package com.stommarket24.domain;

/** Account status. Independent from clinic invitations (see {@link InvitationStatus}). */
public enum UserStatus {
    /** Registered, phone not confirmed: can use the account, can't place an order yet. */
    NEW,
    /** Phone confirmed by SMS code once; never asked again. */
    VERIFIED
}
