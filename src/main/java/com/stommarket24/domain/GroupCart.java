package com.stommarket24.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** The clinic's shared cart. Its row is the lock that serialises every change to the cart and its checkout. */
@Entity
public class GroupCart {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "clinic_id")
    private Clinic clinic;
    @Column(nullable = false) private LocalDateTime updatedAt = LocalDateTime.now();

    protected GroupCart() {}
    public GroupCart(Clinic clinic) { this.clinic = clinic; }

    public Long getId() { return id; }
    public Clinic getClinic() { return clinic; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void touch() { updatedAt = LocalDateTime.now(); }
}
