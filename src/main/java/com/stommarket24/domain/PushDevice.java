package com.stommarket24.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** A phone that can receive push notifications: one FCM token (iOS and Android alike). */
@Entity
public class PushDevice {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false) private Long userId;
    @Column(nullable = false, unique = true, length = 512) private String token;
    @Column(nullable = false, length = 16) private String platform;
    @Column(length = 8) private String lang;
    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();

    protected PushDevice() {}
    public PushDevice(Long userId, String token, String platform, String lang) {
        this.userId = userId; this.token = token; this.platform = platform; this.lang = lang;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getToken() { return token; }
    public String getPlatform() { return platform; }
    public String getLang() { return lang; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void reassign(Long userId, String platform, String lang) { this.userId = userId; this.platform = platform; this.lang = lang; }
}
