package com.stommarket24.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class CallbackRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String name;
    @Column(nullable = false) private String phone;
    @Column(length = 2000) private String text;
    private LocalDateTime createdAt = LocalDateTime.now();

    public CallbackRequest() {}
    public CallbackRequest(String name, String phone, String text) { this.name = name; this.phone = phone; this.text = text; }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getText() { return text; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
