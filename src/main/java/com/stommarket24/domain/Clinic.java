package com.stommarket24.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Clinic {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String name;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "owner_id")
    private AppUser owner;
    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();

    protected Clinic() {}
    public Clinic(String name, AppUser owner) { this.name = name; this.owner = owner; }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public AppUser getOwner() { return owner; }
}
