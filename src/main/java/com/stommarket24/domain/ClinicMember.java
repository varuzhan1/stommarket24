package com.stommarket24.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class ClinicMember {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.EAGER) @JoinColumn(name = "clinic_id")
    private Clinic clinic;
    @ManyToOne(optional = false, fetch = FetchType.EAGER) @JoinColumn(name = "user_id")
    private AppUser user;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private ClinicRole role;
    @Column(nullable = false) private LocalDateTime joinedAt = LocalDateTime.now();

    protected ClinicMember() {}
    public ClinicMember(Clinic clinic, AppUser user, ClinicRole role) { this.clinic = clinic; this.user = user; this.role = role; }

    public Long getId() { return id; }
    public Clinic getClinic() { return clinic; }
    public AppUser getUser() { return user; }
    public ClinicRole getRole() { return role; }
    public LocalDateTime getJoinedAt() { return joinedAt; }
}
