package com.stommarket24.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** /app: the short address the "download the app" QR code leads to. */
@Controller
public class AppPageController {
    @GetMapping({"/app", "/app/"})
    String app() {
        return "forward:/app.html";
    }
}
