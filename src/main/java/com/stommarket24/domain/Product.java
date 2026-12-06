package com.stommarket24.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * {@code @DynamicUpdate}: UPDATE statements only contain changed columns, so saving a product in the
 * admin panel never overwrites a stock_qty that an order changed in the meantime.
 */
@Entity
@org.hibernate.annotations.DynamicUpdate
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String slug;
    private String sku;

    @ManyToOne(fetch = FetchType.EAGER)
    private Category category;
    @ManyToOne(fetch = FetchType.EAGER)
    private Brand brand;

    @Column(nullable = false)
    private String nameRu;
    private String nameHy;
    private String nameEn;
    private String nameKa;
    @Column(length = 1000) private String shortRu;
    @Column(length = 1000) private String shortHy;
    @Column(length = 1000) private String shortEn;
    @Column(length = 1000) private String shortKa;
    @Column(length = 8000) private String descRu;
    @Column(length = 8000) private String descHy;
    @Column(length = 8000) private String descEn;
    @Column(length = 8000) private String descKa;

    @ElementCollection(fetch = FetchType.EAGER)
    @OrderColumn
    private List<Spec> specs = new ArrayList<>();

    /** Price in AMD; null means "price on request". */
    private Long price;
    private Long oldPrice;
    @Enumerated(EnumType.STRING)
    private StockStatus stock = StockStatus.in_stock;
    /** Units on hand; null = not tracked. Changed only by atomic UPDATEs in ProductRepository. */
    private Integer stockQty;
    private String image;
    /** Uploaded source of {@link #image} (kept as is); null for photos imported automatically. */
    private String imageOriginal;
    /** Processed photo waiting for the admin's approval. Not published: the site only ever shows {@link #image}. */
    private String pendingImage;
    private String pendingImageOriginal;
    private LocalDateTime pendingImageAt;
    private String instagramUrl;
    private boolean featured;
    private boolean newArrival;
    private boolean active = true;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    void touch() { updatedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public Brand getBrand() { return brand; }
    public void setBrand(Brand brand) { this.brand = brand; }
    public String getNameRu() { return nameRu; }
    public void setNameRu(String v) { this.nameRu = v; }
    public String getNameHy() { return nameHy; }
    public void setNameHy(String v) { this.nameHy = v; }
    public String getNameEn() { return nameEn; }
    public void setNameEn(String v) { this.nameEn = v; }
    public String getNameKa() { return nameKa; }
    public void setNameKa(String v) { this.nameKa = v; }
    public String getShortRu() { return shortRu; }
    public void setShortRu(String v) { this.shortRu = v; }
    public String getShortHy() { return shortHy; }
    public void setShortHy(String v) { this.shortHy = v; }
    public String getShortEn() { return shortEn; }
    public void setShortEn(String v) { this.shortEn = v; }
    public String getShortKa() { return shortKa; }
    public void setShortKa(String v) { this.shortKa = v; }
    public String getDescRu() { return descRu; }
    public void setDescRu(String v) { this.descRu = v; }
    public String getDescHy() { return descHy; }
    public void setDescHy(String v) { this.descHy = v; }
    public String getDescEn() { return descEn; }
    public void setDescEn(String v) { this.descEn = v; }
    public String getDescKa() { return descKa; }
    public void setDescKa(String v) { this.descKa = v; }
    public List<Spec> getSpecs() { return specs; }
    public void setSpecs(List<Spec> specs) { this.specs = specs; }
    public Long getPrice() { return price; }
    public void setPrice(Long price) { this.price = price; }
    public Long getOldPrice() { return oldPrice; }
    public void setOldPrice(Long oldPrice) { this.oldPrice = oldPrice; }
    public StockStatus getStock() { return stock; }
    public void setStock(StockStatus stock) { this.stock = stock; }
    public Integer getStockQty() { return stockQty; }
    public void setStockQty(Integer stockQty) { this.stockQty = stockQty; }
    /** What the shop shows: a tracked product with 0 units is out of stock. */
    public StockStatus effectiveStock() { return stockQty != null && stockQty <= 0 ? StockStatus.out : stock; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
    public String getImageOriginal() { return imageOriginal; }
    public void setImageOriginal(String v) { this.imageOriginal = v; }
    public String getPendingImage() { return pendingImage; }
    public String getPendingImageOriginal() { return pendingImageOriginal; }
    public LocalDateTime getPendingImageAt() { return pendingImageAt; }
    public void setPendingImage(String styled, String original) {
        this.pendingImage = styled;
        this.pendingImageOriginal = original;
        this.pendingImageAt = styled == null ? null : LocalDateTime.now();
    }
    public String getInstagramUrl() { return instagramUrl; }
    public void setInstagramUrl(String v) { this.instagramUrl = v; }
    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }
    public boolean isNewArrival() { return newArrival; }
    public void setNewArrival(boolean v) { this.newArrival = v; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
