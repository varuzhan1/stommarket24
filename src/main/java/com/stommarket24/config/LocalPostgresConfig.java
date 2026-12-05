package com.stommarket24.config;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Local development database: the application starts a real PostgreSQL server itself
 * (binaries come from Maven), keeps its data in ./data/postgres and connects to it.
 * Nothing has to be installed or configured by hand.
 *
 * For a separate PostgreSQL server (production, Docker) set APP_DB_EMBEDDED=false and DB_URL/DB_USER/DB_PASSWORD.
 */
@Configuration
@ConditionalOnProperty(name = "app.db.embedded", havingValue = "true")
public class LocalPostgresConfig {
    private static final Logger log = LoggerFactory.getLogger(LocalPostgresConfig.class);

    /** One server per JVM, so Spring DevTools restarts reuse it instead of starting a second one. */
    private static EmbeddedPostgres server;

    @Bean
    DataSource dataSource(@Value("${app.db.embedded-dir:./data/postgres}") String dir,
                          @Value("${app.db.embedded-port:5433}") int port) {
        EmbeddedPostgres pg = start(Paths.get(dir).toAbsolutePath().normalize(), port);
        return DataSourceBuilder.create()
                .url(pg.getJdbcUrl("postgres", "postgres"))
                .username("postgres")
                .password("postgres")
                .build();
    }

    private static synchronized EmbeddedPostgres start(Path dir, int port) {
        if (server != null) return server;
        try {
            Files.createDirectories(dir);
            server = EmbeddedPostgres.builder()
                    .setDataDirectory(dir)
                    .setCleanDataDirectory(false)
                    .setPort(port)
                    .start();
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try { server.close(); } catch (IOException ignored) { }
            }));
            log.info("Local PostgreSQL started on port {} (data: {})", port, dir);
            return server;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not start the local PostgreSQL in " + dir
                    + ". Is another copy of the app already running?", e);
        }
    }
}
