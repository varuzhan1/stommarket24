package com.stommarket24.web;

import io.swagger.v3.oas.annotations.tags.Tag;
import com.stommarket24.web.Dtos.LoginForm;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Session login for customers, clinic owners, doctors and admins (JSON in, session cookie out). */
@Tag(name = "Авторизация")
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final SessionLogin sessionLogin;

    public AuthController(SessionLogin sessionLogin) { this.sessionLogin = sessionLogin; }

    @PostMapping("/login")
    Map<String, Object> login(@RequestBody LoginForm f, HttpServletRequest req, HttpServletResponse res) {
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

    private static List<String> roles(Authentication auth) {
        return auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).map(a -> a.replace("ROLE_", "")).sorted().toList();
    }
}
