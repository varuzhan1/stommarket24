package com.stommarket24.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class GroupCartItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "cart_id")
    private GroupCart cart;
    @ManyToOne(optional = false, fetch = FetchType.EAGER) @JoinColumn(name = "product_id")
    private Product product;
    @ManyToOne(optional = false, fetch = FetchType.EAGER) @JoinColumn(name = "added_by")
    private AppUser addedBy;
    @Column(nullable = false) private int qty;
    @Column(nullable = false) private LocalDateTime addedAt = LocalDateTime.now();

    protected GroupCartItem() {}
    public GroupCartItem(GroupCart cart, Product product, AppUser addedBy, int qty) {
        this.cart = cart; this.product = product; this.addedBy = addedBy; this.qty = qty;
    }

    public Long getId() { return id; }
    public GroupCart getCart() { return cart; }
    public Product getProduct() { return product; }
    public AppUser getAddedBy() { return addedBy; }
    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }
    public LocalDateTime getAddedAt() { return addedAt; }
}
