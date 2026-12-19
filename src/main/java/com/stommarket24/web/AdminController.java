package com.stommarket24.web;

import io.swagger.v3.oas.annotations.tags.Tag;
import com.stommarket24.domain.*;
import com.stommarket24.repo.*;
import com.stommarket24.service.ImageStorage;
import com.stommarket24.service.ProductPhotoService;
import com.stommarket24.web.Dtos.OrderPatch;
import com.stommarket24.web.Dtos.ProductDto;
import com.stommarket24.web.Dtos.ProductForm;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

import static com.stommarket24.service.Slugs.clean;
import static com.stommarket24.service.Slugs.slugify;

@Tag(name = "Админка")
@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {
    private final ProductRepository products;
    private final CategoryRepository categories;
    private final BrandRepository brands;
    private final OrderRepository orders;
    private final CallbackRequestRepository callbacks;
    private final ImageStorage images;
    private final com.stommarket24.service.OrderService orderService;
    private final ProductPhotoService photos;
    private final com.stommarket24.service.SiteSettings settings;
    private final com.stommarket24.service.PushService push;

    public AdminController(ProductRepository products, CategoryRepository categories, BrandRepository brands,
                           OrderRepository orders, CallbackRequestRepository callbacks, ImageStorage images,
                           com.stommarket24.service.OrderService orderService, ProductPhotoService photos,
                           com.stommarket24.service.SiteSettings settings, com.stommarket24.service.PushService push) {
        this.products = products; this.categories = categories; this.brands = brands;
        this.orders = orders; this.callbacks = callbacks; this.images = images; this.orderService = orderService;
        this.photos = photos; this.settings = settings; this.push = push;
    }

    /* ---------------- Site settings ---------------- */

    @GetMapping("/settings")
    Map<String, Object> settings() {
        return Map.of("soon_notice", settings.flag(com.stommarket24.service.SiteSettings.SOON_NOTICE, true));
    }

    /** Body: {"soon_notice": true|false}. Evicts the cached /meta so the storefront sees it at once. */
    @org.springframework.cache.annotation.CacheEvict(cacheNames = "meta", allEntries = true)
    @PutMapping("/settings")
    Map<String, Object> updateSettings(@RequestBody Map<String, Object> body) {
        if (body.get("soon_notice") instanceof Boolean b) settings.setFlag(com.stommarket24.service.SiteSettings.SOON_NOTICE, b);
        return settings();
    }

    @GetMapping("/stats")
    Map<String, Object> stats() {
        return Map.of(
                "products", products.count(),
                "no_price", products.countByPriceIsNull(),
                "no_image", products.countByImageIsNull(),
                "photos_pending", products.countByPendingImageIsNotNull(),
                "orders_new", orders.countByStatus(OrderStatus.NEW),
                "orders_total", orders.count(),
                "revenue", orders.deliveredRevenue(),
                "messages", callbacks.count());
    }

    /* ---------------- Products ---------------- */

    @GetMapping("/products")
    @Transactional(readOnly = true)
    List<ProductDto> listProducts() {
        return products.findAllByOrderByIdDesc().stream().map(ProductDto::of).toList();
    }

    @GetMapping("/products/{id}")
    @Transactional(readOnly = true)
    ProductDto getProduct(@PathVariable Long id) {
        return ProductDto.of(products.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found")));
    }

    @org.springframework.cache.annotation.CacheEvict(cacheNames = "meta", allEntries = true)
    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    ProductDto createProduct(@RequestBody ProductForm f) {
        if (clean(f.nameRu(), 300) == null) throw new ApiException(HttpStatus.BAD_REQUEST, "name_ru_required");
        Product p = new Product();
        String slug = slugify(f.slug() != null ? f.slug() : f.nameEn() != null ? f.nameEn() : f.nameRu());
        if (products.existsBySlug(slug)) slug += "-" + Long.toString(System.currentTimeMillis(), 36);
        p.setSlug(slug);
        apply(p, f);
        return ProductDto.of(products.save(p));
    }

    @org.springframework.cache.annotation.CacheEvict(cacheNames = "meta", allEntries = true)
    @PutMapping("/products/{id}")
    @Transactional
    ProductDto updateProduct(@PathVariable Long id, @RequestBody ProductForm f) {
        Product p = products.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found"));
        apply(p, f);
        return ProductDto.of(products.save(p));
    }

    @org.springframework.cache.annotation.CacheEvict(cacheNames = "meta", allEntries = true)
    @DeleteMapping("/products/{id}")
    Map<String, Object> deleteProduct(@PathVariable Long id) {
        products.deleteById(id);
        return Map.of("ok", true);
    }

    private void apply(Product p, ProductForm f) {
        if (f.nameRu() != null) p.setNameRu(clean(f.nameRu(), 300));
        if (f.nameHy() != null) p.setNameHy(clean(f.nameHy(), 300));
        if (f.nameEn() != null) p.setNameEn(clean(f.nameEn(), 300));
        if (f.nameKa() != null) p.setNameKa(clean(f.nameKa(), 300));
        if (f.shortRu() != null) p.setShortRu(clean(f.shortRu(), 1000));
        if (f.shortHy() != null) p.setShortHy(clean(f.shortHy(), 1000));
        if (f.shortEn() != null) p.setShortEn(clean(f.shortEn(), 1000));
        if (f.shortKa() != null) p.setShortKa(clean(f.shortKa(), 1000));
        if (f.descRu() != null) p.setDescRu(clean(f.descRu(), 8000));
        if (f.descHy() != null) p.setDescHy(clean(f.descHy(), 8000));
        if (f.descEn() != null) p.setDescEn(clean(f.descEn(), 8000));
        if (f.descKa() != null) p.setDescKa(clean(f.descKa(), 8000));
        if (f.sku() != null) p.setSku(clean(f.sku(), 100));
        if (f.image() != null) p.setImage(clean(f.image(), 500));
        if (f.instagramUrl() != null) p.setInstagramUrl(clean(f.instagramUrl(), 500));
        if (f.price() != null) p.setPrice(money(f.price()));
        if (f.oldPrice() != null) p.setOldPrice(money(f.oldPrice()));
        if (f.stock() != null) p.setStock(f.stock());
        if (f.stockQty() != null) p.setStockQty(qty(f.stockQty()));
        if (f.categoryId() != null) p.setCategory(f.categoryId() <= 0 ? null : categories.findById(f.categoryId()).orElse(null));
        if (f.brandId() != null) p.setBrand(f.brandId() <= 0 ? null : brands.findById(f.brandId()).orElse(null));
        if (f.isFeatured() != null) p.setFeatured(f.isFeatured());
        if (f.isNew() != null) p.setNewArrival(f.isNew());
        if (f.isActive() != null) p.setActive(f.isActive());
        if (f.specs() != null) {
            p.getSpecs().clear();
            f.specs().stream().filter(s -> s.getValue() != null && !s.getValue().isBlank()).limit(30).forEach(p.getSpecs()::add);
        }
        if (p.getNameRu() == null) throw new ApiException(HttpStatus.BAD_REQUEST, "name_ru_required");
    }

    /** "" -> null (stock not tracked), otherwise units on hand (0..1 000 000). */
    private static Integer qty(String v) {
        if (v.isBlank()) return null;
        try {
            int n = Integer.parseInt(v.strip());
            if (n < 0 || n > 1_000_000) throw new NumberFormatException();
            return n;
        } catch (NumberFormatException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "bad_stock_qty");
        }
    }

    /** "" -> null (price on request), otherwise a non-negative whole number of AMD. */
    private static Long money(String v) {
        if (v.isBlank()) return null;
        try {
            long n = Math.round(Double.parseDouble(v.strip()));
            if (n < 0) throw new NumberFormatException();
            return n;
        } catch (NumberFormatException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "bad_price");
        }
    }

    /* ---------------- Product photo: process → preview → accept / reject ---------------- */

    /** The processed photo waiting for approval, or {"draft": null}. */
    @GetMapping("/products/{id}/photo-draft")
    Map<String, Object> photoDraft(@PathVariable Long id) {
        return draftBody(photos.draft(id));
    }

    /** Uploads a photo: the original is kept, a styled copy is made. Nothing is published yet. */
    @PostMapping("/products/{id}/photo-draft")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, Object> uploadPhotoDraft(@PathVariable Long id, @RequestParam("file") MultipartFile file) throws IOException {
        return draftBody(photos.upload(id, file));
    }

    /** Publishes the processed photo on the site. */
    @PostMapping("/products/{id}/photo-draft/accept")
    ProductDto acceptPhotoDraft(@PathVariable Long id) {
        return ProductDto.of(photos.accept(id));
    }

    /** Rejects the processed photo; the site keeps the current one. */
    @DeleteMapping("/products/{id}/photo-draft")
    Map<String, Object> rejectPhotoDraft(@PathVariable Long id) {
        photos.reject(id);
        return Map.of("ok", true);
    }

    private static Map<String, Object> draftBody(ProductPhotoService.Draft d) {
        Map<String, Object> body = new HashMap<>();
        body.put("draft", d);
        return body;
    }

    /** Stores a file as is (no processing, no approval). Kept for API clients; the admin panel uses photo-draft. */
    @PostMapping("/upload")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, Object> upload(@RequestParam("file") MultipartFile file) throws IOException {
        return Map.of("url", images.saveUpload(file));
    }

    /* ---------------- Categories & brands ---------------- */

    @GetMapping("/categories")
    List<Category> listCategories() { return categories.findAllByOrderBySortAscNameRuAsc(); }

    @org.springframework.cache.annotation.CacheEvict(cacheNames = "meta", allEntries = true)
    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    Category createCategory(@RequestBody Map<String, String> b) {
        String ru = clean(b.get("name_ru"), 200);
        if (ru == null) throw new ApiException(HttpStatus.BAD_REQUEST, "name_ru_required");
        String slug = slugify(b.getOrDefault("name_en", null) != null && !b.get("name_en").isBlank() ? b.get("name_en") : ru);
        Category c = new Category(slug, ru, clean(b.get("name_hy"), 200), clean(b.get("name_en"), 200),
                clean(b.get("icon"), 40), parseInt(b.get("sort")));
        c.setNameKa(clean(b.get("name_ka"), 200));
        return categories.save(c);
    }

    @org.springframework.cache.annotation.CacheEvict(cacheNames = "meta", allEntries = true)
    @PutMapping("/categories/{id}")
    Category updateCategory(@PathVariable Long id, @RequestBody Map<String, String> b) {
        Category c = categories.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found"));
        if (b.containsKey("name_ru") && clean(b.get("name_ru"), 200) != null) c.setNameRu(clean(b.get("name_ru"), 200));
        if (b.containsKey("name_hy")) c.setNameHy(clean(b.get("name_hy"), 200));
        if (b.containsKey("name_en")) c.setNameEn(clean(b.get("name_en"), 200));
        if (b.containsKey("name_ka")) c.setNameKa(clean(b.get("name_ka"), 200));
        if (b.containsKey("icon")) c.setIcon(clean(b.get("icon"), 40));
        if (b.containsKey("sort")) c.setSort(parseInt(b.get("sort")));
        return categories.save(c);
    }

    @org.springframework.cache.annotation.CacheEvict(cacheNames = "meta", allEntries = true)
    @DeleteMapping("/categories/{id}")
    @Transactional
    Map<String, Object> deleteCategory(@PathVariable Long id) {
        products.findAll().stream().filter(p -> p.getCategory() != null && p.getCategory().getId().equals(id)).forEach(p -> p.setCategory(null));
        categories.deleteById(id);
        return Map.of("ok", true);
    }

    @GetMapping("/brands")
    List<Brand> listBrands() { return brands.findAllByOrderByNameAsc(); }

    @org.springframework.cache.annotation.CacheEvict(cacheNames = "meta", allEntries = true)
    @PostMapping("/brands")
    @ResponseStatus(HttpStatus.CREATED)
    Brand createBrand(@RequestBody Map<String, String> b) {
        String name = clean(b.get("name"), 200);
        if (name == null) throw new ApiException(HttpStatus.BAD_REQUEST, "name_required");
        return brands.save(new Brand(slugify(name), name, clean(b.get("country"), 100)));
    }

    @org.springframework.cache.annotation.CacheEvict(cacheNames = "meta", allEntries = true)
    @PutMapping("/brands/{id}")
    Brand updateBrand(@PathVariable Long id, @RequestBody Map<String, String> b) {
        Brand br = brands.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found"));
        if (b.containsKey("name") && clean(b.get("name"), 200) != null) br.setName(clean(b.get("name"), 200));
        if (b.containsKey("country")) br.setCountry(clean(b.get("country"), 100));
        return brands.save(br);
    }

    @org.springframework.cache.annotation.CacheEvict(cacheNames = "meta", allEntries = true)
    @DeleteMapping("/brands/{id}")
    @Transactional
    Map<String, Object> deleteBrand(@PathVariable Long id) {
        products.findAll().stream().filter(p -> p.getBrand() != null && p.getBrand().getId().equals(id)).forEach(p -> p.setBrand(null));
        brands.deleteById(id);
        return Map.of("ok", true);
    }

    private static int parseInt(String s) {
        try { return s == null ? 0 : Integer.parseInt(s.strip()); } catch (NumberFormatException e) { return 0; }
    }

    /* ---------------- Orders & callbacks ---------------- */

    @GetMapping("/orders")
    List<CustomerOrder> listOrders(@RequestParam(required = false) OrderStatus status) {
        return status == null ? orders.findAllByOrderByIdDesc() : orders.findByStatusOrderByIdDesc(status);
    }

    @PatchMapping("/orders/{id}")
    CustomerOrder patchOrder(@PathVariable Long id, @RequestBody OrderPatch patch) {
        return orderService.changeStatus(id, patch.status(), patch.paymentStatus());
    }

    /** "Send to all" push (log-only until FCM is switched on). Body: {title, body}. */
    @PostMapping("/push/broadcast")
    Map<String, Object> pushBroadcast(@RequestBody Map<String, String> body) {
        return Map.of("devices", push.broadcast(body.get("title"), body.get("body")), "enabled", push.enabled());
    }

    @GetMapping("/messages")
    List<CallbackRequest> messages() { return callbacks.findAllByOrderByIdDesc(); }
}
