package com.stommarket24.service;

import com.stommarket24.domain.Product;
import com.stommarket24.repo.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Stream;

/** Catalog queries. The catalog is small (hundreds of items), so filtering happens in memory. */
@Service
@Transactional(readOnly = true)
public class CatalogService {
    private final ProductRepository products;

    public CatalogService(ProductRepository products) { this.products = products; }

    public List<Product> search(String q, String category, List<String> brands, boolean featuredOnly, String sort) {
        Stream<Product> s = products.findByActiveTrue().stream();
        if (q != null && !q.isBlank()) {
            String needle = q.toLowerCase(Locale.ROOT).strip();
            s = s.filter(p -> Stream.of(p.getNameRu(), p.getNameHy(), p.getNameEn(), p.getNameKa(), p.getShortRu(), p.getSku(),
                            p.getBrand() == null ? null : p.getBrand().getName())
                    .anyMatch(v -> v != null && v.toLowerCase(Locale.ROOT).contains(needle)));
        }
        if (category != null && !category.isBlank()) {
            s = s.filter(p -> p.getCategory() != null && category.equals(p.getCategory().getSlug()));
        }
        if (brands != null && !brands.isEmpty()) {
            s = s.filter(p -> p.getBrand() != null && brands.contains(p.getBrand().getSlug()));
        }
        if (featuredOnly) s = s.filter(Product::isFeatured);
        Comparator<Product> byPriceAsc = Comparator.comparing(Product::getPrice, Comparator.nullsLast(Comparator.naturalOrder()));
        Comparator<Product> cmp = switch (sort == null ? "popular" : sort) {
            case "new" -> Comparator.comparing(Product::getCreatedAt).thenComparing(Product::getId).reversed();
            case "price_asc" -> byPriceAsc;
            case "price_desc" -> Comparator.comparing(Product::getPrice, Comparator.nullsFirst(Comparator.<Long>naturalOrder())).reversed();
            case "name" -> Comparator.comparing(Product::getNameRu, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparing(Product::isFeatured).thenComparing(Product::getId).reversed();
        };
        return s.sorted(cmp).toList();
    }

    public Optional<Product> bySlug(String slug) {
        return products.findBySlug(slug).filter(Product::isActive);
    }

    public List<Product> related(Product p) {
        return products.findByActiveTrue().stream()
                .filter(o -> !o.getId().equals(p.getId()))
                .filter(o -> (p.getCategory() != null && o.getCategory() != null && o.getCategory().getId().equals(p.getCategory().getId()))
                        || (p.getBrand() != null && o.getBrand() != null && o.getBrand().getId().equals(p.getBrand().getId())))
                .sorted(Comparator.comparing(Product::isFeatured).reversed())
                .limit(4).toList();
    }

    public Map<Long, Long> countsByCategory() {
        Map<Long, Long> m = new HashMap<>();
        products.findByActiveTrue().forEach(p -> { if (p.getCategory() != null) m.merge(p.getCategory().getId(), 1L, Long::sum); });
        return m;
    }

    public Map<Long, Long> countsByBrand() {
        Map<Long, Long> m = new HashMap<>();
        products.findByActiveTrue().forEach(p -> { if (p.getBrand() != null) m.merge(p.getBrand().getId(), 1L, Long::sum); });
        return m;
    }
}
