package com.stommarket24.web;

import com.stommarket24.config.AdminAccess;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * The admin panel page. There is no separate admin sign-in any more: everybody signs in on the store's account page,
 * and /admin/ opens the panel for accounts with the ADMIN role.
 * <ul>
 *   <li>not signed in: to the common sign-in, which comes back here afterwards;</li>
 *   <li>signed in without the ADMIN role: back to the store (the panel and its API answer 403 anyway);</li>
 *   <li>admin: the panel.</li>
 * </ul>
 * /admin/login is kept as an old address and leads to the common sign-in.
 */
@Controller
public class AdminPagesController {
    static final String SIGN_IN = "redirect:/account.html?next=/admin/";

    private final AdminAccess adminAccess;

    public AdminPagesController(AdminAccess adminAccess) { this.adminAccess = adminAccess; }

    @GetMapping({"/admin", "/admin/"})
    String panel() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (adminAccess.isAdmin(a)) return "forward:/admin/index.html";
        return signedIn(a) ? "redirect:/" : SIGN_IN;
    }

    @GetMapping({"/admin/login", "/admin/login/", "/admin/login.html"})
    String oldLoginPage() {
        return adminAccess.isAdmin(SecurityContextHolder.getContext().getAuthentication()) ? "redirect:/admin/" : SIGN_IN;
    }

    private static boolean signedIn(Authentication a) {
        return a != null && a.isAuthenticated() && !(a instanceof org.springframework.security.authentication.AnonymousAuthenticationToken);
    }
}
