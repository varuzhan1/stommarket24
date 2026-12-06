package com.stommarket24.domain;

import jakarta.persistence.*;

@Entity
public class Category {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String slug;
    @Column(nullable = false)
    private String nameRu;
    private String nameHy;
    private String nameEn;
    private String nameKa;
    private String icon;
    private int sort;

    public Category() {}
    public Category(String slug, String nameRu, String nameHy, String nameEn, String icon, int sort) {
        this.slug = slug; this.nameRu = nameRu; this.nameHy = nameHy; this.nameEn = nameEn; this.icon = icon; this.sort = sort;
    }

    public Long getId() { return id; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getNameRu() { return nameRu; }
    public void setNameRu(String nameRu) { this.nameRu = nameRu; }
    public String getNameHy() { return nameHy; }
    public void setNameHy(String nameHy) { this.nameHy = nameHy; }
    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }
    public String getNameKa() { return nameKa; }
    public void setNameKa(String nameKa) { this.nameKa = nameKa; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public int getSort() { return sort; }
    public void setSort(int sort) { this.sort = sort; }
}
