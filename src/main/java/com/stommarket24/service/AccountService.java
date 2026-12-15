package com.stommarket24.service;

import com.stommarket24.domain.*;
import com.stommarket24.repo.*;
import com.stommarket24.web.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

import static com.stommarket24.service.Slugs.clean;

/** Registration and the signed-in customer. */
@Service
public class AccountService {
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final AppUserRepository users;
    private final ClinicService clinics;
    private final PasswordEncoder encoder;
    private final String adminEmail;
    private final com.stommarket24.repo.ClinicMemberRepository members;
    private final com.stommarket24.repo.PhoneVerificationRepository phoneCodes;

    public AccountService(AppUserRepository users, ClinicService clinics, PasswordEncoder encoder,
                          @Value("${app.admin.email:admin@stommarket24.local}") String adminEmail,
                          com.stommarket24.repo.ClinicMemberRepository members, com.stommarket24.repo.PhoneVerificationRepository phoneCodes) {
        this.users = users; this.clinics = clinics; this.encoder = encoder; this.adminEmail = adminEmail;
        this.members = members; this.phoneCodes = phoneCodes;
    }

    public record Registration(String email, String password, String name, String phone, AccountType accountType, String clinicName,
                               String clinicAddress) {}

    @Transactional
    public AppUser register(Registration r) {
        Map<String, String> errors = new LinkedHashMap<>();
        String email = r.email() == null ? null : r.email().strip().toLowerCase();
        String name = clean(r.name(), 120), phone = PhoneVerificationService.normalize(r.phone());
        AccountType type = r.accountType() == null ? AccountType.CUSTOMER : r.accountType();
        String clinicName = clean(r.clinicName(), 120), clinicAddress = clean(r.clinicAddress(), 300);
        if (email == null || email.length() > 120 || !EMAIL.matcher(email).matches()) errors.put("email", "invalid");
        if (r.password() == null || r.password().length() < 8 || r.password().length() > 100) errors.put("password", "min_8");
        if (name == null) errors.put("name", "required");
        if (phone == null) errors.put("phone", r.phone() == null || r.phone().isBlank() ? "required" : "invalid");
        if (!errors.isEmpty()) throw new ApiException(HttpStatus.BAD_REQUEST, Map.of("error", "validation", "fields", errors));
        if (users.existsByEmailIgnoreCase(email) || email.equalsIgnoreCase(adminEmail)) {
            throw new ApiException(HttpStatus.CONFLICT, Map.of("error", "email_taken", "suggest", "login"));
        }
        // One account per phone. This check gives a friendly answer; the UNIQUE constraint (ux_app_user_phone)
        // decides when two sign-ups with the same number arrive at the same moment (see ApiErrorHandler).
        if (users.existsByPhone(phone)) throw new ApiException(HttpStatus.CONFLICT, Map.of("error", "phone_taken", "suggest", "login"));
        AppUser fresh = new AppUser(email, encoder.encode(r.password()), name, phone, type);
        fresh.setClinicDetails(clinicName, clinicAddress);   // both optional
        AppUser u = users.saveAndFlush(fresh);
        // An owner who already named the clinic gets it (with its shared cart) right away; otherwise later via "New clinic".
        if (type == AccountType.CLINIC_OWNER && clinicName != null) clinics.create(u, clinicName);
        return u;
    }

    /** The signed-in user (customers and admins alike: an admin is a store user too), or 401. */
    @Transactional(readOnly = true)
    public AppUser current(Authentication auth) {
        if (auth == null || auth instanceof AnonymousAuthenticationToken || !auth.isAuthenticated()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "unauthorized");
        }
        return users.findByEmailIgnoreCase(auth.getName()).orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "customers_only"));
    }

    /** Customer id for an optional session (guest checkout -> null). */
    @Transactional(readOnly = true)
    public Long userIdOrNull(Authentication auth) {
        if (auth == null || auth instanceof AnonymousAuthenticationToken || !auth.isAuthenticated()) return null;
        return users.findByEmailIgnoreCase(auth.getName()).map(AppUser::getId).orElse(null);
    }

    /**
     * Name and the optional clinic details (null = keep, "" = clear). The phone changes only through SMS
     * confirmation ({@link PhoneVerificationService}).
     */
    @Transactional
    public AppUser updateProfile(AppUser u, String name, String clinicName, String clinicAddress) {
        AppUser fresh = users.findById(u.getId()).orElseThrow();
        if (name != null) {
            String n = clean(name, 120);
            if (n == null) throw new ApiException(HttpStatus.BAD_REQUEST, Map.of("error", "validation", "fields", Map.of("name", "required")));
            fresh.setName(n);
        }
        if (clinicName != null || clinicAddress != null) {
            fresh.setClinicDetails(clinicName != null ? clean(clinicName, 120) : fresh.getClinicName(),
                    clinicAddress != null ? clean(clinicAddress, 300) : fresh.getClinicAddress());
        }
        return fresh;
    }

    /**
     * Deletes the customer's account after the password is confirmed: leaves clinics where they are a doctor,
     * removes SMS codes and scrubs the profile (see {@link AppUser#anonymize()}). Orders stay for accounting.
     */
    @Transactional
    public void deleteAccount(AppUser u, String password) {
        AppUser fresh = users.findById(u.getId()).orElseThrow();
        if (password == null || !encoder.matches(password, fresh.getPasswordHash())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "invalid_password");
        }
        // The shop must not lose its admin panel by accident: an admin account is removed only after the role is taken away.
        if (fresh.hasRole(Role.ADMIN)) throw new ApiException(HttpStatus.CONFLICT, "admin_account");
        members.findByUserIdOrderByIdAsc(fresh.getId()).stream()
                .filter(m -> m.getRole() == com.stommarket24.domain.ClinicRole.DOCTOR)
                .forEach(members::delete);
        phoneCodes.deleteByUserId(fresh.getId());
        fresh.anonymize();
    }
}
