package com.stommarket24.web;

import io.swagger.v3.oas.annotations.tags.Tag;
import com.stommarket24.domain.Brand;
import com.stommarket24.domain.CallbackRequest;
import com.stommarket24.domain.Category;
import com.stommarket24.domain.Product;
import com.stommarket24.payment.PaymentRegistry;
import com.stommarket24.repo.BrandRepository;
import com.stommarket24.repo.CallbackRequestRepository;
import com.stommarket24.repo.CategoryRepository;
import com.stommarket24.service.CatalogService;
import com.stommarket24.service.SiteSettings;
import com.stommarket24.web.Dtos.CallbackForm;
import com.stommarket24.web.Dtos.ProductDto;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.*;

import static com.stommarket24.service.Slugs.clean;

@Tag(name = "Каталог")
@RestController
@RequestMapping("/api/v1")
public class PublicController {
    private final CatalogService catalog;
    private final CategoryRepository categories;
    private final BrandRepository brands;
    private final CallbackRequestRepository callbacks;
    private final PaymentRegistry payments;
    private final SiteSettings settings;

    public PublicController(CatalogService catalog, CategoryRepository categories, BrandRepository brands,
                            CallbackRequestRepository callbacks, PaymentRegistry payments, SiteSettings settings) {
        this.catalog = catalog; this.categories = categories; this.brands = brands; this.callbacks = callbacks; this.payments = payments;
        this.settings = settings;
    }

    @GetMapping("/health")
    Map<String, Object> health() { return Map.of("ok", true); }

    /**
     * Cached: every page asks for it (header, filters), it scans the whole catalog to count products per
     * category/brand, and it only changes when an admin edits the catalog (AdminController evicts it).
     * Product lists and stock are deliberately NOT cached — they must always be current.
     */
    @GetMapping("/meta")
    @org.springframework.cache.annotation.Cacheable("meta")
    public Map<String, Object> meta() {
        Map<Long, Long> catCounts = catalog.countsByCategory();
        Map<Long, Long> brandCounts = catalog.countsByBrand();
        List<Map<String, Object>> cats = new ArrayList<>();
        for (Category c : categories.findAllByOrderBySortAscNameRuAsc()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", c.getId()); m.put("slug", c.getSlug()); m.put("name_ru", c.getNameRu()); m.put("name_hy", c.getNameHy());
            m.put("name_en", c.getNameEn()); m.put("name_ka", c.getNameKa()); m.put("icon", c.getIcon()); m.put("count", catCounts.getOrDefault(c.getId(), 0L));
            cats.add(m);
        }
        List<Map<String, Object>> brs = new ArrayList<>();
        for (Brand b : brands.findAllByOrderByNameAsc()) {
            long n = brandCounts.getOrDefault(b.getId(), 0L);
            if (n == 0) continue;
            brs.add(Map.of("id", b.getId(), "slug", b.getSlug(), "name", b.getName(),
                    "country", Objects.toString(b.getCountry(), ""), "count", n));
        }
        return Map.of(
                "categories", cats,
                "brands", brs,
                "payment_methods", payments.enabledMethods(),
                "countries", List.of(Map.of("code", "AM", "free_delivery", true), Map.of("code", "GE", "free_delivery", true)),
                "contacts", Map.of("instagram", "https://www.instagram.com/stommarket24_/"),
                "soon_notice", settings.flag(SiteSettings.SOON_NOTICE, true));
    }

    @GetMapping("/products")
    List<ProductDto> products(@RequestParam(required = false) String q, @RequestParam(required = false) String category,
                              @RequestParam(required = false) String brand, @RequestParam(required = false) String featured,
                              @RequestParam(required = false, defaultValue = "popular") String sort) {
        List<String> brandList = brand == null || brand.isBlank() ? List.of() : Arrays.asList(brand.split(","));
        return catalog.search(q, category, brandList, featured != null, sort).stream().map(ProductDto::of).toList();
    }

    @GetMapping("/products/{slug}")
    Map<String, Object> product(@PathVariable String slug) {
        Product p = catalog.bySlug(slug).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found"));
        return Map.of("product", ProductDto.of(p), "related", catalog.related(p).stream().map(ProductDto::of).toList());
    }

    @PostMapping("/messages")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, Object> callback(@RequestBody CallbackForm f) {
        String name = clean(f.name(), 120), phone = clean(f.phone(), 40);
        if (name == null || phone == null) throw new ApiException(HttpStatus.BAD_REQUEST, "name_phone_required");
        callbacks.save(new CallbackRequest(name, phone, clean(f.text(), 2000)));
        return Map.of("ok", true);
    }
}
