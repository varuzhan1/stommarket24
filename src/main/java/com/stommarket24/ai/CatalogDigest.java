package com.stommarket24.ai;

import com.stommarket24.domain.Product;
import com.stommarket24.domain.Spec;
import com.stommarket24.repo.ProductRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Comparator;
import java.util.List;

/**
 * Plain-text summary of the live catalog that the AI consultant answers from.
 * Rebuilt at most every few minutes, so admin edits (prices, stock, new products) reach the chat quickly
 * while the text stays byte-identical between requests and the API prompt cache keeps working.
 */
@Component
public class CatalogDigest {
    private static final long TTL_MS = 5 * 60_000;
    private final ProductRepository products;
    private volatile String cached;
    private volatile long builtAt;

    private final TransactionTemplate tx;

    public CatalogDigest(ProductRepository products, PlatformTransactionManager txm) {
        this.products = products;
        this.tx = new TransactionTemplate(txm);
        this.tx.setReadOnly(true);
    }

    public String text() {
        long now = System.currentTimeMillis();
        if (cached == null || now - builtAt > TTL_MS) {
            cached = tx.execute(st -> build());
            builtAt = now;
        }
        return cached;
    }

    private String build() {
        List<Product> list = products.findByActiveTrue().stream().sorted(Comparator.comparing(Product::getId)).toList();
        StringBuilder sb = new StringBuilder();
        for (Product p : list) {
            sb.append("- ").append(nz(p.getNameRu()));
            if (p.getNameEn() != null && !p.getNameEn().equals(p.getNameRu())) sb.append(" / ").append(p.getNameEn());
            sb.append("\n  link: /product.html?slug=").append(p.getSlug());
            if (p.getBrand() != null) sb.append("\n  brand: ").append(p.getBrand().getName());
            if (p.getCategory() != null) sb.append("\n  category: ").append(nz(p.getCategory().getNameRu())).append(" / ").append(nz(p.getCategory().getNameEn()));
            sb.append("\n  price: ").append(p.getPrice() == null ? "on request (manager confirms by phone)" : p.getPrice() + " AMD");
            if (p.getOldPrice() != null) sb.append(" (was ").append(p.getOldPrice()).append(" AMD)");
            sb.append("\n  availability: ").append(stock(p));
            if (p.getShortRu() != null) sb.append("\n  summary: ").append(clip(p.getShortRu(), 400));
            String desc = p.getDescRu() != null ? p.getDescRu() : p.getDescEn();
            if (desc != null) sb.append("\n  description: ").append(clip(desc, 1200));
            if (p.getSpecs() != null && !p.getSpecs().isEmpty()) {
                sb.append("\n  specs: ");
                for (Spec s : p.getSpecs()) sb.append(nz(s.getRu() != null ? s.getRu() : s.getEn())).append(" = ").append(nz(s.getValue())).append("; ");
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    private static String stock(Product p) {
        if (p.getStock() == null) return "unknown";
        return switch (p.getStock()) {
            case in_stock -> p.getStockQty() != null && p.getStockQty() <= 0 ? "out of stock" : "in stock";
            case on_order -> "on order (delivered after ordering from the supplier)";
            case out -> "out of stock";
        };
    }

    private static String nz(String s) { return s == null ? "" : s; }
    private static String clip(String s, int max) {
        String one = s.replaceAll("\\s+", " ").trim();
        return one.length() <= max ? one : one.substring(0, max) + "…";
    }
}
