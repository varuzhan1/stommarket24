package com.stommarket24.web;

import com.stommarket24.service.StockPhotos;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.Duration;

/** /media/{name}.jpg — design photos: served locally once downloaded, otherwise redirected to the Unsplash CDN. */
@Hidden
@RestController
public class MediaController {
    private final StockPhotos photos;

    public MediaController(StockPhotos photos) { this.photos = photos; }

    @GetMapping("/media/{name}.jpg")
    ResponseEntity<?> media(@PathVariable String name) {
        String id = StockPhotos.PHOTOS.get(name);
        if (id == null) return ResponseEntity.notFound().build();
        return photos.local(name)
                .<ResponseEntity<?>>map(f -> ResponseEntity.ok()
                        .cacheControl(CacheControl.maxAge(Duration.ofDays(30)))
                        .contentType(MediaType.IMAGE_JPEG)
                        .body(new FileSystemResource(f)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.FOUND).location(URI.create(StockPhotos.remoteUrl(id))).build());
    }
}
