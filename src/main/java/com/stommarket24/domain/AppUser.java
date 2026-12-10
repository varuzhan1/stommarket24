package com.stommarket24.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "app_user")
public class AppUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true) private String email;
    @Column(nullable = false) private String passwordHash;
    @Column(nullable = false) private String name;
    private String phone;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private AccountType accountType = AccountType.CUSTOMER;
    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
    @Enumerated(EnumType.STRING) @Column(nullable = false) private UserStatus status = UserStatus.NEW;
    private LocalDateTime phoneVerifiedAt;
    private String clinicName;
    private String clinicAddress;

    protected AppUser() {}
    public AppUser(String email, String passwordHash, String name, String phone, AccountType type) {
        this.email = email; this.passwordHash = passwordHash; this.name = name; this.phone = phone; this.accountType = type;
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public AccountType getAccountType() { return accountType; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public UserStatus getStatus() { return status; }
    public LocalDateTime getPhoneVerifiedAt() { return phoneVerifiedAt; }
    /** Optional; used as checkout defaults only. */
    public String getClinicName() { return clinicName; }
    public String getClinicAddress() { return clinicAddress; }
    public void setClinicDetails(String name, String address) { this.clinicName = name; this.clinicAddress = address; }
    /**
     * Account deletion (App Store rule 5.1.1(v)): personal data is removed, the row stays so past orders,
     * clinics and cart lines keep their references. The login can never match again ("!" is not a BCrypt hash).
     */
    public void anonymize() {
        this.email = "deleted-" + id + "@deleted.invalid";
        this.passwordHash = "!";
        this.name = "—";
        this.phone = null;
        this.status = UserStatus.NEW;
        this.phoneVerifiedAt = null;
        this.clinicName = null;
        this.clinicAddress = null;
    }

    public boolean isVerified() { return status == UserStatus.VERIFIED; }
    /** The only way to become VERIFIED: a confirmed SMS code for this phone. */
    public void verifyPhone(String phone) { this.phone = phone; this.status = UserStatus.VERIFIED; this.phoneVerifiedAt = LocalDateTime.now(); }
}
