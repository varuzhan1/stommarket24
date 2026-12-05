package com.stommarket24.domain;

import jakarta.persistence.*;

@Entity
public class Brand {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String slug;
    @Column(nullable = false)
    private String name;
    private String country;

    public Brand() {}
    public Brand(String slug, String name, String country) { this.slug = slug; this.name = name; this.country = country; }

    public Long getId() { return id; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
}
