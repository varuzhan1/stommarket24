package com.stommarket24.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Owner -> registered user invitation to a clinic's shared cart. One row per (clinic, invitee). */
@Entity
public class ClinicInvitation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.EAGER) @JoinColumn(name = "clinic_id")
    private Clinic clinic;
    @ManyToOne(optional = false, fetch = FetchType.EAGER) @JoinColumn(name = "invitee_id")
    private AppUser invitee;
    @ManyToOne(optional = false, fetch = FetchType.EAGER) @JoinColumn(name = "invited_by")
    private AppUser invitedBy;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private InvitationStatus status = InvitationStatus.PENDING;
    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime respondedAt;

    protected ClinicInvitation() {}
    public ClinicInvitation(Clinic clinic, AppUser invitee, AppUser invitedBy) {
        this.clinic = clinic; this.invitee = invitee; this.invitedBy = invitedBy;
    }

    /** Re-invite after a decline / cancel / removal. */
    public void reopen(AppUser by) {
        this.invitedBy = by; this.status = InvitationStatus.PENDING; this.createdAt = LocalDateTime.now(); this.respondedAt = null;
    }
    public void respond(InvitationStatus s) { this.status = s; this.respondedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public Clinic getClinic() { return clinic; }
    public AppUser getInvitee() { return invitee; }
    public AppUser getInvitedBy() { return invitedBy; }
    public InvitationStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getRespondedAt() { return respondedAt; }
}
