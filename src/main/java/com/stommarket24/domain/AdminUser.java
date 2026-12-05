package com.stommarket24.domain;

import jakarta.persistence.*;

@Entity
public class AdminUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false) private String email;
    @Column(nullable = false) private String passwordHash;

    public AdminUser() {}
    public AdminUser(String email, String passwordHash) { this.email = email; this.passwordHash = passwordHash; }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
}
