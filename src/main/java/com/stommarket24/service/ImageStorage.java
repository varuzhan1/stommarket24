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
        return saveUpload(file, "");
    }

    /** Saves the upload byte for byte under {@code folder} (e.g. "originals/"). */
    public String saveUpload(MultipartFile file, String folder) throws IOException {
        checkImage(file);
        try (InputStream in = file.getInputStream()) {
            return save(in, folder + uniqueName(file) + extension(file.getContentType()));
        }
    }

    public static void checkImage(MultipartFile file) {
        if (file == null || file.isEmpty() || !TYPES.contains(file.getContentType())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "image_required");
        }
    }

    /**
     * "{time}-{slug of the original file name}", without extension. ASCII only: a Cyrillic file name
     * would fail on a server whose file system encoding is not UTF-8 and needs escaping in URLs.
     */
    public static String uniqueName(MultipartFile file) {
        String base = Slugs.slugify(file.getOriginalFilename() == null ? "photo" : file.getOriginalFilename().replaceAll("\\.[^.]+$", ""))
                .replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
        return Long.toString(System.currentTimeMillis(), 36) + "-" + (base.isEmpty() ? "photo" : base);
    }

    private static String extension(String contentType) {
        return switch (contentType) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "image/gif" -> ".gif";
            default -> ".jpg";
        };
    }

    public String save(InputStream in, String fileName) throws IOException {
        Path target = dir.resolve(fileName).normalize();
        if (!target.startsWith(dir)) throw new IOException("bad file name");
        Files.createDirectories(target.getParent());
        Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        return "/uploads/" + fileName;
    }
}
