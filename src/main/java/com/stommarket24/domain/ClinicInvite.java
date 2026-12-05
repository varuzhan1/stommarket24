package com.stommarket24.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class ClinicInvite {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.EAGER) @JoinColumn(name = "clinic_id")
    private Clinic clinic;
    @Column(nullable = false, unique = true) private String token;
    /** If set, only the user with this e-mail can accept the invite. */
    private String email;
    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
    @Column(nullable = false) private LocalDateTime expiresAt;
    private Long usedBy;
    private LocalDateTime usedAt;

    protected ClinicInvite() {}
    public ClinicInvite(Clinic clinic, String token, String email, LocalDateTime expiresAt) {
        this.clinic = clinic; this.token = token; this.email = email; this.expiresAt = expiresAt;
    }

    public Long getId() { return id; }
    public Clinic getClinic() { return clinic; }
    public String getToken() { return token; }
    public String getEmail() { return email; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public Long getUsedBy() { return usedBy; }
    public LocalDateTime getUsedAt() { return usedAt; }
    public void markUsed(Long userId) { this.usedBy = userId; this.usedAt = LocalDateTime.now(); }
}
