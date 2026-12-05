package com.stommarket24.service;

import com.stommarket24.domain.Product;
import com.stommarket24.repo.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Downloads the cover photo of each product's public Instagram post (og:image)
 * for products that have an Instagram link but no photo yet.
 */
@Service
public class InstagramPhotoImporter {
    private static final Logger log = LoggerFactory.getLogger(InstagramPhotoImporter.class);
    private static final Pattern OG = Pattern.compile("<meta[^>]+property=\"og:image\"[^>]+content=\"([^\"]+)\"|content=\"([^\"]+)\"[^>]+property=\"og:image\"");
    private static final String UA = "facebookexternalhit/1.1 (+http://www.facebook.com/externalhit_uatext.php)";

    private final ProductRepository products;
    private final ImageStorage storage;
    private final boolean enabled;
    private final HttpClient http = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(Duration.ofSeconds(10)).build();

    public InstagramPhotoImporter(ProductRepository products, ImageStorage storage,
                                  @Value("${app.instagram.import-photos:true}") boolean enabled) {
        this.products = products; this.storage = storage; this.enabled = enabled;
    }

    @Async
    @EventListener(ApplicationReadyEvent.class)
    public void importMissing() {
        if (!enabled) return;
        int ok = 0, fail = 0;
        for (Product p : products.findAll()) {
            if (p.getImage() != null || p.getInstagramUrl() == null) continue;
            try {
                String html = get(p.getInstagramUrl(), String.class);
                Matcher m = OG.matcher(html);
                if (!m.find()) throw new IllegalStateException("og:image not found");
                String url = (m.group(1) != null ? m.group(1) : m.group(2)).replace("&amp;", "&");
                byte[] img = get(url, byte[].class);
                p.setImage(storage.save(new ByteArrayInputStream(img), p.getSlug() + ".jpg"));
                products.save(p);
                ok++;
            } catch (Exception e) {
                fail++;
                log.warn("Instagram photo for '{}' not imported: {}", p.getSlug(), e.getMessage());
            }
        }
        if (ok + fail > 0) log.info("Instagram photos imported: {}, failed: {}", ok, fail);
    }

    @SuppressWarnings("unchecked")
    private <T> T get(String url, Class<T> type) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url)).header("User-Agent", UA).timeout(Duration.ofSeconds(20)).build();
        if (type == String.class) {
            HttpResponse<String> r = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (r.statusCode() != 200) throw new IllegalStateException("HTTP " + r.statusCode());
            return (T) r.body();
        }
        HttpResponse<byte[]> r = http.send(req, HttpResponse.BodyHandlers.ofByteArray());
        if (r.statusCode() != 200) throw new IllegalStateException("HTTP " + r.statusCode());
        return (T) r.body();
    }
}
