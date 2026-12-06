package com.stommarket24.service;

import com.stommarket24.domain.Product;
import com.stommarket24.repo.ProductRepository;
import com.stommarket24.web.ApiException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Upload → automatic styling → admin preview → accept / reject.
 *
 * <p>The uploaded file is stored untouched under /uploads/originals/, the styled version under
 * /uploads/styled/. Both stay "pending" on the product: the site keeps showing the current photo
 * ({@link Product#getImage()}) until the admin accepts. Rejecting only clears the pending photo; files
 * are never deleted, so every original is kept.
 */
@Service
public class ProductPhotoService {
    private final ProductRepository products;
    private final ImageStorage storage;
    private final ProductPhotoStyler styler;

    public ProductPhotoService(ProductRepository products, ImageStorage storage, ProductPhotoStyler styler) {
        this.products = products; this.storage = storage; this.styler = styler;
    }

    public record Draft(String original, String styled, LocalDateTime createdAt) {
        static Draft of(Product p) {
            return p.getPendingImage() == null ? null : new Draft(p.getPendingImageOriginal(), p.getPendingImage(), p.getPendingImageAt());
        }
    }

    @Transactional(readOnly = true)
    public Draft draft(Long productId) {
        return Draft.of(find(productId));
    }

    /** Stores the original, makes the styled version and keeps both as the product's pending photo. */
    @Transactional
    public Draft upload(Long productId, MultipartFile file) throws IOException {
        Product p = find(productId);
        ImageStorage.checkImage(file);
        byte[] bytes = file.getBytes();
        byte[] styled = styler.style(bytes); // fails with 400 before anything is written for a broken file
        String name = ImageStorage.uniqueName(file);
        String original = storage.saveUpload(file, "originals/");
        String styledUrl = storage.save(new ByteArrayInputStream(styled), "styled/" + name + ".jpg");
        p.setPendingImage(styledUrl, original);
        products.save(p);
        return Draft.of(p);
    }

    /** Publishes the pending photo. */
    @CacheEvict(cacheNames = "meta", allEntries = true)
    @Transactional
    public Product accept(Long productId) {
        Product p = find(productId);
        if (p.getPendingImage() == null) throw new ApiException(HttpStatus.CONFLICT, "no_pending_photo");
        p.setImage(p.getPendingImage());
        p.setImageOriginal(p.getPendingImageOriginal());
        p.setPendingImage(null, null);
        return products.save(p);
    }

    /** Drops the pending photo; the published one stays as it was. */
    @Transactional
    public void reject(Long productId) {
        Product p = find(productId);
        p.setPendingImage(null, null);
        products.save(p);
    }

    private Product find(Long id) {
        return products.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found"));
    }
}
