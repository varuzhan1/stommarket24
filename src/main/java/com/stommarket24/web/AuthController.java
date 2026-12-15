package com.stommarket24.web;

import io.swagger.v3.oas.annotations.tags.Tag;
import com.stommarket24.web.Dtos.LoginForm;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.stommarket24.config.AdminAccess;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Session login (JSON in, session cookie out): one sign-in for every account. What the account may do is decided by its
 * roles (USER, CLINIC_OWNER, ADMIN), which come back here so the site can show the admin panel button.
 */
@Tag(name = "Авторизация")
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final SessionLogin sessionLogin;
    private final AdminAccess adminAccess;

    public AuthController(SessionLogin sessionLogin, AdminAccess adminAccess) { this.sessionLogin = sessionLogin; this.adminAccess = adminAccess; }

    @PostMapping("/login")
    Map<String, Object> login(@RequestBody LoginForm f, HttpServletRequest req, HttpServletResponse res) {
        // Same form for customers and admins; an admin simply gets ADMIN among the roles.
        Authentication auth = sessionLogin.login(f.email(), f.password(), req, res);
        return Map.of("email", auth.getName(), "roles", roles(auth));
    }

    @PostMapping("/logout")
    Map<String, Object> logout(HttpServletRequest req) {
        var s = req.getSession(false);
        if (s != null) s.invalidate();
        SecurityContextHolder.clearContext();
        return Map.of("ok", true);
    }

    @GetMapping("/me")
    Map<String, Object> me(Authentication auth) {
        if (auth == null || auth instanceof AnonymousAuthenticationToken || !auth.isAuthenticated()) throw new ApiException(HttpStatus.UNAUTHORIZED, "unauthorized");
        return Map.of("email", auth.getName(), "roles", roles(auth));
    }

    /** Roles of the session; ADMIN only while the database still grants it (see AdminAccess). */
    private List<String> roles(Authentication auth) {
        boolean admin = adminAccess.isAdmin(auth);
        return auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).map(a -> a.replace("ROLE_", ""))
                .filter(r -> admin || !"ADMIN".equals(r)).sorted().toList();
    }

}
