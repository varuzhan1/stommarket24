package com.stommarket24.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false) private Long userId;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private NotificationType type;
    @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "invitation_id")
    private ClinicInvitation invitation;
    private String clinicName;
    private String actorName;
    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime readAt;

    protected Notification() {}
    public Notification(Long userId, NotificationType type, ClinicInvitation invitation, String clinicName, String actorName) {
        this.userId = userId; this.type = type; this.invitation = invitation; this.clinicName = clinicName; this.actorName = actorName;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public NotificationType getType() { return type; }
    public ClinicInvitation getInvitation() { return invitation; }
    public String getClinicName() { return clinicName; }
    public String getActorName() { return actorName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getReadAt() { return readAt; }
    public void markRead() { if (readAt == null) readAt = LocalDateTime.now(); }
}
