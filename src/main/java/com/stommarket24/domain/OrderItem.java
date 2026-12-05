package com.stommarket24.domain;

import jakarta.persistence.*;

@Entity
public class OrderItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long productId;
    @Column(nullable = false)
    private String name;
    /** Unit price at the moment of the order; null = price on request. */
    private Long price;
    private int qty;

    public OrderItem() {}
    public OrderItem(Long productId, String name, Long price, int qty) {
        this.productId = productId; this.name = name; this.price = price; this.qty = qty;
    }

    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public String getName() { return name; }
    public Long getPrice() { return price; }
    public int getQty() { return qty; }
}
