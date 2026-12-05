package com.stommarket24.service;

import com.stommarket24.web.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.Set;

/** Stores product photos on disk (app.uploads-dir) and serves them under /uploads/. */
@Component
public class ImageStorage {
    private static final Set<String> TYPES = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");
    private final Path dir;

    public ImageStorage(@Value("${app.uploads-dir:./data/uploads}") String dir) throws IOException {
        this.dir = Paths.get(dir).toAbsolutePath().normalize();
        Files.createDirectories(this.dir);
    }

    public Path dir() { return dir; }

    public String saveUpload(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty() || !TYPES.contains(file.getContentType())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "image_required");
        }
        String ext = switch (file.getContentType()) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "image/gif" -> ".gif";
            default -> ".jpg";
        };
        String base = Slugs.slugify(file.getOriginalFilename() == null ? "photo" : file.getOriginalFilename().replaceAll("\\.[^.]+$", ""));
        try (InputStream in = file.getInputStream()) {
            return save(in, Long.toString(System.currentTimeMillis(), 36) + "-" + base + ext);
        }
    }

    public String save(InputStream in, String fileName) throws IOException {
        Path target = dir.resolve(fileName).normalize();
        if (!target.startsWith(dir)) throw new IOException("bad file name");
        Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        return "/uploads/" + fileName;
    }
}
