package com.stommarket24.web;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Admin panel pages, kept apart from the store: /admin/login is the admin's own sign-in page, and /admin/ opens the
 * panel only for a signed-in admin (everyone else is sent to /admin/login first).
 */
@Controller
public class AdminPagesController {

    @GetMapping({"/admin", "/admin/"})
    String panel() {
        return isAdmin() ? "forward:/admin/index.html" : "redirect:/admin/login";
    }

    @GetMapping({"/admin/login", "/admin/login/"})
    String login() {
        return isAdmin() ? "redirect:/admin/" : "forward:/admin/login.html";
    }

    private static boolean isAdmin() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return a != null && a.isAuthenticated() && a.getAuthorities().stream().anyMatch(g -> "ROLE_ADMIN".equals(g.getAuthority()));
    }
}
