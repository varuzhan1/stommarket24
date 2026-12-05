package com.stommarket24.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** One SMS code sent to a user. Only the SHA-256 of the code is stored. */
@Entity
public class PhoneVerification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false) private Long userId;
    @Column(nullable = false) private String phone;
    @Column(nullable = false) private String codeHash;
    @Column(nullable = false) private int attempts;
    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
    @Column(nullable = false) private LocalDateTime expiresAt;
    private LocalDateTime consumedAt;

    protected PhoneVerification() {}
    public PhoneVerification(Long userId, String phone, String codeHash, LocalDateTime expiresAt) {
        this.userId = userId; this.phone = phone; this.codeHash = codeHash; this.expiresAt = expiresAt;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getPhone() { return phone; }
    public String getCodeHash() { return codeHash; }
    public int getAttempts() { return attempts; }
    public void failedAttempt() { attempts++; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public LocalDateTime getConsumedAt() { return consumedAt; }
    public void consume() { consumedAt = LocalDateTime.now(); }
}
