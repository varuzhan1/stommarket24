package com.stommarket24.service;

import com.stommarket24.domain.*;
import com.stommarket24.repo.*;
import com.stommarket24.web.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import static com.stommarket24.service.Slugs.clean;

/**
 * Clinics, their members and invitations.
 *
 * <p>Permissions (checked here, on every call, against the database — never trusted from the client):
 * <ul>
 *   <li>only a CLINIC_OWNER account can create a clinic;</li>
 *   <li>the clinic OWNER invites and removes doctors and is the only one who can place the group order;</li>
 *   <li>a DOCTOR (any registered user who accepted an invite) can view the catalog and the shared cart and add to it.</li>
 * </ul>
 */
@Service
public class ClinicService {
    private static final SecureRandom RND = new SecureRandom();
    private static final int INVITE_DAYS = 7;

    private final ClinicRepository clinics;
    private final ClinicMemberRepository members;
    private final ClinicInviteRepository invites;
    private final GroupCartRepository carts;
    private final AppUserRepository users;

    public ClinicService(ClinicRepository clinics, ClinicMemberRepository members, ClinicInviteRepository invites,
                         GroupCartRepository carts, AppUserRepository users) {
        this.clinics = clinics; this.members = members; this.invites = invites; this.carts = carts; this.users = users;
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

    /** Single-use link for a doctor; optionally bound to one e-mail. */
    @Transactional
    public ClinicInvite invite(AppUser owner, Long clinicId, String email) {
        ClinicMember m = requireOwner(owner, clinicId);
        byte[] b = new byte[24];
        RND.nextBytes(b);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(b);
        String e = email == null || email.isBlank() ? null : email.strip().toLowerCase();
        return invites.save(new ClinicInvite(m.getClinic(), token, e, LocalDateTime.now().plusDays(INVITE_DAYS)));
    }

    @Transactional(readOnly = true)
    public List<ClinicInvite> openInvites(AppUser owner, Long clinicId) {
        requireOwner(owner, clinicId);
        return invites.findByClinicIdAndUsedByIsNullOrderByIdDesc(clinicId);
    }

    /** Accepts an invite. The invite row is locked, so one link can't be used twice even by parallel requests. */
    @Transactional
    public ClinicMember join(AppUser u, String token) {
        ClinicInvite inv = token == null ? null : invites.lockByToken(token.strip()).orElse(null);
        if (inv == null) throw new ApiException(HttpStatus.NOT_FOUND, "invite_not_found");
        Long clinicId = inv.getClinic().getId();
        var existing = members.findByClinicIdAndUserId(clinicId, u.getId());
        if (existing.isPresent()) return existing.get();
        if (inv.getUsedBy() != null) throw new ApiException(HttpStatus.GONE, "invite_used");
        if (inv.getExpiresAt().isBefore(LocalDateTime.now())) throw new ApiException(HttpStatus.GONE, "invite_expired");
        if (inv.getEmail() != null && !inv.getEmail().equalsIgnoreCase(u.getEmail())) throw new ApiException(HttpStatus.FORBIDDEN, "invite_for_other_email");
        inv.markUsed(u.getId());
        return members.save(new ClinicMember(inv.getClinic(), users.getReferenceById(u.getId()), ClinicRole.DOCTOR));
    }

    @Transactional
    public void removeMember(AppUser owner, Long clinicId, Long userId) {
        requireOwner(owner, clinicId);
        ClinicMember m = members.findByClinicIdAndUserId(clinicId, userId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found"));
        if (m.getRole() == ClinicRole.OWNER) throw new ApiException(HttpStatus.BAD_REQUEST, "cannot_remove_owner");
        members.delete(m);
    }
}
