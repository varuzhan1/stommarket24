package com.stommarket24.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;

/**
 * Design photos used across the site (hero, categories, banners).
 * All photos are from Unsplash and free to use under the Unsplash License (https://unsplash.com/license).
 * On startup they are downloaded once into {uploads}/stock; until then /media/** redirects to the Unsplash CDN.
 */
@Service
public class StockPhotos {
    private static final Logger log = LoggerFactory.getLogger(StockPhotos.class);

    /** name -> Unsplash photo id */
    public static final Map<String, String> PHOTOS = Map.ofEntries(
            Map.entry("hero", "photo-1588776814546-daab30f310ce"),
            Map.entry("clinic", "photo-1629909613654-28e377c37b09"),
            Map.entry("cabinet", "photo-1598256989800-fe5f95da9787"),
            Map.entry("consult", "photo-1777331903190-341a3dd0441b"),
            Map.entry("endodontics", "photo-1642844744022-d76a9af3711a"),
            Map.entry("composites", "photo-1606811971618-4486d14f3f99"),
            Map.entry("composite-tints", "photo-1728102192583-fa36dba10304"),
            Map.entry("adhesives", "photo-1606811856475-5e6fcdc6e509"),
            Map.entry("whitening", "photo-1677026010083-78ec7f1b84ed"),
            Map.entry("impression", "photo-1593022356769-11f762e25ed9"),
            Map.entry("cements", "photo-1771442873038-dda05b6ca447"),
            Map.entry("apex-locators", "photo-1698749778813-ad5f2814e50f"),
            Map.entry("handpieces", "photo-1643660527095-bfb19b49994a"),
            Map.entry("orthodontics", "photo-1564420228450-d9a5bc8d6565"),
            Map.entry("photo", "photo-1698749778813-ad5f2814e50f"),
            Map.entry("disinfection", "photo-1728342057953-94bfad8f0e7e"),
            Map.entry("books", "photo-1777331903190-341a3dd0441b"),
            Map.entry("implants", "photo-1771442873035-474765b40ac6"));

    private final Path dir;
    private final boolean enabled;
    private final HttpClient http = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(10)).build();

    public StockPhotos(ImageStorage storage, @Value("${app.stock-photos.download:true}") boolean enabled) {
        this.dir = storage.dir().resolve("stock");
        this.enabled = enabled;
    }

    public static String remoteUrl(String id) {
        return "https://images.unsplash.com/" + id + "?w=1600&q=80&fm=jpg&fit=max";
    }

    /** Local file if already downloaded. */
    public Optional<Path> local(String name) {
        if (!PHOTOS.containsKey(name)) return Optional.empty();
        Path f = dir.resolve(name + ".jpg");
        return Files.exists(f) ? Optional.of(f) : Optional.empty();
    }

    @Async
    @EventListener(ApplicationReadyEvent.class)
    public void downloadMissing() {
        if (!enabled) return;
        int ok = 0;
        try {
            Files.createDirectories(dir);
            for (var e : PHOTOS.entrySet()) {
                Path f = dir.resolve(e.getKey() + ".jpg");
                if (Files.exists(f)) continue;
                HttpResponse<Path> r = http.send(HttpRequest.newBuilder(URI.create(remoteUrl(e.getValue())))
                        .timeout(Duration.ofSeconds(30)).build(), HttpResponse.BodyHandlers.ofFile(Paths.get(f + ".part")));
                if (r.statusCode() == 200) {
                    Files.move(r.body(), f);
                    ok++;
                } else {
                    Files.deleteIfExists(r.body());
                }
            }
        } catch (Exception ex) {
            log.warn("Design photos not downloaded yet ({}); the site uses the Unsplash CDN meanwhile.", ex.getMessage());
        }
        if (ok > 0) log.info("Design photos downloaded: {}", ok);
    }
}
