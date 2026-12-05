package com.stommarket24.service;

import com.stommarket24.domain.*;
import com.stommarket24.repo.*;
import com.stommarket24.web.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Inviting registered users (doctors) to a clinic's shared cart, inside the personal account.
 *
 * <p>The invitation has its own status (PENDING / ACCEPTED / DECLINED / CANCELLED) that is not related to the
 * user's own status (NEW / VERIFIED). Rules, all checked here against the database:
 * <ul>
 *   <li>only the clinic OWNER can search users, invite and cancel;</li>
 *   <li>only the invited user can accept or decline, and only while the invitation is PENDING;</li>
 *   <li>the invitation row is locked while it is answered, so a double click or two tabs can't accept twice;</li>
 *   <li>after a decline / cancel / removal the owner can invite the same person again (the row is reopened).</li>
 * </ul>
 */
@Service
public class InvitationService {
    private final ClinicService clinicService;
    private final ClinicRepository clinics;
    private final ClinicMemberRepository members;
    private final ClinicInvitationRepository invitations;
    private final NotificationRepository notifications;
    private final AppUserRepository users;

    public InvitationService(ClinicService clinicService, ClinicRepository clinics, ClinicMemberRepository members,
                             ClinicInvitationRepository invitations, NotificationRepository notifications, AppUserRepository users) {
        this.clinicService = clinicService; this.clinics = clinics; this.members = members;
        this.invitations = invitations; this.notifications = notifications; this.users = users;
    }

    public record Found(AppUser user, boolean member, InvitationStatus invitation) {}

    /**
     * Exact match only (full e-mail, or a confirmed phone number), so the search can't be used to list the
     * shop's customers. At most 5 results.
     */
    @Transactional(readOnly = true)
    public List<Found> search(AppUser owner, Long clinicId, String q) {
        clinicService.requireOwner(owner, clinicId);
        String s = q == null ? "" : q.strip();
        if (s.length() < 3 || s.length() > 120) return List.of();
        List<AppUser> hits = new ArrayList<>();
        if (s.contains("@")) {
            users.findByEmailIgnoreCase(s).ifPresent(hits::add);
        } else {
            String phone = PhoneVerificationService.normalize(s);
            if (phone != null) hits.addAll(users.findByPhoneAndStatus(phone, UserStatus.VERIFIED));
        }
        return hits.stream().limit(5).map(u -> new Found(u,
                members.findByClinicIdAndUserId(clinicId, u.getId()).isPresent(),
                invitations.findByClinicIdAndInviteeId(clinicId, u.getId()).map(ClinicInvitation::getStatus).orElse(null))).toList();
    }

    @Transactional
    public ClinicInvitation invite(AppUser owner, Long clinicId, Long inviteeId) {
        clinicService.requireOwner(owner, clinicId);
        Clinic clinic = clinics.lockById(clinicId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found"));
        if (inviteeId == null) throw new ApiException(HttpStatus.BAD_REQUEST, Map.of("error", "validation", "fields", Map.of("user_id", "required")));
        if (inviteeId.equals(owner.getId())) throw new ApiException(HttpStatus.CONFLICT, "cannot_invite_self");
        AppUser invitee = users.findById(inviteeId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "user_not_found"));
        if (members.findByClinicIdAndUserId(clinicId, inviteeId).isPresent()) throw new ApiException(HttpStatus.CONFLICT, "already_member");
        AppUser by = users.getReferenceById(owner.getId());
        ClinicInvitation inv = invitations.findByClinicIdAndInviteeId(clinicId, inviteeId).orElse(null);
        if (inv != null && inv.getStatus() == InvitationStatus.PENDING) throw new ApiException(HttpStatus.CONFLICT, "already_invited");
        if (inv == null) inv = invitations.save(new ClinicInvitation(clinic, invitee, by));
        else inv.reopen(by);
        notifications.save(new Notification(inviteeId, NotificationType.CLINIC_INVITATION, inv, clinic.getName(), owner.getName()));
        return inv;
    }

    @Transactional(readOnly = true)
    public List<ClinicInvitation> forClinic(AppUser owner, Long clinicId) {
        clinicService.requireOwner(owner, clinicId);
        return invitations.findByClinicIdOrderByCreatedAtDesc(clinicId).stream()
                .filter(i -> i.getStatus() != InvitationStatus.ACCEPTED).toList();
    }

    @Transactional
    public ClinicInvitation cancel(AppUser owner, Long clinicId, Long invitationId) {
        clinicService.requireOwner(owner, clinicId);
        ClinicInvitation inv = invitations.lockById(invitationId)
                .filter(i -> i.getClinic().getId().equals(clinicId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found"));
        if (inv.getStatus() != InvitationStatus.PENDING) throw new ApiException(HttpStatus.CONFLICT, Map.of("error", "invitation_not_pending", "status", inv.getStatus()));
        inv.respond(InvitationStatus.CANCELLED);
        return inv;
    }

    /** Pending invitations addressed to me. */
    @Transactional(readOnly = true)
    public List<ClinicInvitation> mine(AppUser u) {
        return invitations.findByInviteeIdAndStatusOrderByCreatedAtDesc(u.getId(), InvitationStatus.PENDING);
    }

    @Transactional
    public ClinicInvitation accept(AppUser u, Long invitationId) {
        ClinicInvitation inv = lockMine(u, invitationId);
        inv.respond(InvitationStatus.ACCEPTED);
        if (members.findByClinicIdAndUserId(inv.getClinic().getId(), u.getId()).isEmpty()) {
            members.save(new ClinicMember(inv.getClinic(), users.getReferenceById(u.getId()), ClinicRole.DOCTOR));
        }
        notifications.save(new Notification(inv.getInvitedBy().getId(), NotificationType.INVITATION_ACCEPTED, inv, inv.getClinic().getName(), u.getName()));
        return inv;
    }

    @Transactional
    public ClinicInvitation decline(AppUser u, Long invitationId) {
        ClinicInvitation inv = lockMine(u, invitationId);
        inv.respond(InvitationStatus.DECLINED);
        notifications.save(new Notification(inv.getInvitedBy().getId(), NotificationType.INVITATION_DECLINED, inv, inv.getClinic().getName(), u.getName()));
        return inv;
    }

    /** Someone else's invitation answers 404, so ids can't be probed. */
    private ClinicInvitation lockMine(AppUser u, Long invitationId) {
        ClinicInvitation inv = invitations.lockById(invitationId)
                .filter(i -> i.getInvitee().getId().equals(u.getId()))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found"));
        if (inv.getStatus() != InvitationStatus.PENDING) throw new ApiException(HttpStatus.CONFLICT, Map.of("error", "invitation_not_pending", "status", inv.getStatus()));
        return inv;
    }
}
