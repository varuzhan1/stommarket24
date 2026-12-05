package com.stommarket24.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Prints where to open the site once the app is ready. */
@Component
public class StartupBanner {
    private static final Logger log = LoggerFactory.getLogger(StartupBanner.class);

    @Value("${server.port:8080}")
    private int port;

    @EventListener(ApplicationReadyEvent.class)
    public void ready() {
        String base = "http://localhost:" + port;
        log.info("""

                ==============================================================
                  Stommarket24 is running
                  Site:     {}
                  Admin:    {}/admin/
                  API docs: {}/swagger-ui.html
                ==============================================================""", base, base, base);
    }
}
