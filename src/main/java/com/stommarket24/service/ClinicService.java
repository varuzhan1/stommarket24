package com.stommarket24.service;

import com.stommarket24.domain.*;
import com.stommarket24.repo.*;
import com.stommarket24.web.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static com.stommarket24.service.Slugs.clean;

/**
 * Clinics and their members (invitations: {@link InvitationService}).
 *
 * <p>Permissions (checked here, on every call, against the database — never trusted from the client):
 * <ul>
 *   <li>only a CLINIC_OWNER account can create a clinic;</li>
 *   <li>the clinic OWNER invites and removes doctors and is the only one who can place the group order;</li>
 *   <li>a DOCTOR (a registered user who accepted the owner's invitation) can view the catalog and the shared cart and add to it.</li>
 * </ul>
 */
@Service
public class ClinicService {
    private final ClinicRepository clinics;
    private final ClinicMemberRepository members;
    private final NotificationRepository notifications;
    private final GroupCartRepository carts;
    private final AppUserRepository users;

    public ClinicService(ClinicRepository clinics, ClinicMemberRepository members, NotificationRepository notifications,
                         GroupCartRepository carts, AppUserRepository users) {
        this.clinics = clinics; this.members = members; this.notifications = notifications; this.carts = carts; this.users = users;
    }

    @Transactional
    public Clinic create(AppUser owner, String name) {
        if (owner.getAccountType() != AccountType.CLINIC_OWNER) throw new ApiException(HttpStatus.FORBIDDEN, "clinic_owner_only");
        String n = clean(name, 120);
        if (n == null) throw new ApiException(HttpStatus.BAD_REQUEST, Map.of("error", "validation", "fields", Map.of("name", "required")));
        Clinic c = clinics.save(new Clinic(n, owner));
        members.save(new ClinicMember(c, owner, ClinicRole.OWNER));
        carts.save(new GroupCart(c));
        return c;
    }

    @Transactional(readOnly = true)
    public List<ClinicMember> memberships(AppUser u) { return members.findByUserIdOrderByIdAsc(u.getId()); }

    /** Any member, otherwise 403 (404 if the clinic doesn't exist). */
    @Transactional(readOnly = true)
    public ClinicMember requireMember(AppUser u, Long clinicId) {
        if (!clinics.existsById(clinicId)) throw new ApiException(HttpStatus.NOT_FOUND, "not_found");
        return members.findByClinicIdAndUserId(clinicId, u.getId()).orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "not_a_member"));
    }

    @Transactional(readOnly = true)
    public ClinicMember requireOwner(AppUser u, Long clinicId) {
        ClinicMember m = requireMember(u, clinicId);
        if (m.getRole() != ClinicRole.OWNER) throw new ApiException(HttpStatus.FORBIDDEN, "only_owner");
        return m;
    }

    @Transactional(readOnly = true)
    public List<ClinicMember> members(AppUser u, Long clinicId) {
        requireMember(u, clinicId);
        return members.findByClinicIdOrderByIdAsc(clinicId);
    }

    @Transactional
    public void removeMember(AppUser owner, Long clinicId, Long userId) {
        requireOwner(owner, clinicId);
        ClinicMember m = members.findByClinicIdAndUserId(clinicId, userId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found"));
        if (m.getRole() == ClinicRole.OWNER) throw new ApiException(HttpStatus.BAD_REQUEST, "cannot_remove_owner");
        members.delete(m);
        notifications.save(new Notification(userId, NotificationType.REMOVED_FROM_CLINIC, null, m.getClinic().getName(), owner.getName()));
    }
}
