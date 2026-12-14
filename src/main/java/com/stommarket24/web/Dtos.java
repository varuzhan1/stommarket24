package com.stommarket24.web;

import com.stommarket24.domain.*;
import java.util.List;

public final class Dtos {
    private Dtos() {}

    public record ProductDto(
            Long id, String slug, String sku, Long categoryId, String categorySlug, String categoryRu, String categoryHy, String categoryEn, String categoryKa,
            Long brandId, String brandSlug, String brandName,
            String nameRu, String nameHy, String nameEn, String nameKa, String shortRu, String shortHy, String shortEn, String shortKa,
            String descRu, String descHy, String descEn, String descKa, List<Spec> specs,
            Long price, Long oldPrice, StockStatus stock, StockStatus stockSetting, Integer stockQty, String image, String instagramUrl,
            boolean isFeatured, boolean isNew, boolean isActive) {

        public static ProductDto of(Product p) {
            Category c = p.getCategory();
            Brand b = p.getBrand();
            return new ProductDto(p.getId(), p.getSlug(), p.getSku(),
                    c == null ? null : c.getId(), c == null ? null : c.getSlug(), c == null ? null : c.getNameRu(),
                    c == null ? null : c.getNameHy(), c == null ? null : c.getNameEn(), c == null ? null : c.getNameKa(),
                    b == null ? null : b.getId(), b == null ? null : b.getSlug(), b == null ? null : b.getName(),
                    p.getNameRu(), p.getNameHy(), p.getNameEn(), p.getNameKa(), p.getShortRu(), p.getShortHy(), p.getShortEn(), p.getShortKa(),
                    p.getDescRu(), p.getDescHy(), p.getDescEn(), p.getDescKa(), List.copyOf(p.getSpecs()),
                    p.getPrice(), p.getOldPrice(), p.effectiveStock(), p.getStock(), p.getStockQty(), p.getImage(), p.getInstagramUrl(),
                    p.isFeatured(), p.isNewArrival(), p.isActive());
        }
    }

    /** Admin create/update payload. Null fields are left unchanged on update. */
    public record ProductForm(
            String slug, String sku, Long categoryId, Long brandId,
            String nameRu, String nameHy, String nameEn, String nameKa, String shortRu, String shortHy, String shortEn, String shortKa,
            String descRu, String descHy, String descEn, String descKa, List<Spec> specs,
            String price, String oldPrice, StockStatus stock, String stockQty, String image, String instagramUrl,
            Boolean isFeatured, Boolean isNew, Boolean isActive) {}

    public record OrderLine(Long id, Integer qty) {}

    public record OrderRequest(String name, String phone, String email, String clinic, String country, String city,
                               String address, String comment, String paymentMethod, String lang, List<OrderLine> items) {}

    public record CallbackForm(String name, String phone, String text) {}

    /** scope "admin" = the admin sign-in page (/admin/login); anything else = the store (site and apps), where admins can't sign in. */
    public record LoginForm(String email, String password, String scope) {
        public boolean admin() { return "admin".equalsIgnoreCase(scope); }
    }

    public record OrderPatch(OrderStatus status, PaymentStatus paymentStatus) {}
}
