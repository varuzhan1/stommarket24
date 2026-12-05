package com.stommarket24.web;

import io.swagger.v3.oas.annotations.tags.Tag;
import com.stommarket24.web.Dtos.LoginForm;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** Session-based login for the admin panel (JSON in, session cookie out). */
@Tag(name = "Авторизация")
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthenticationManager authManager;
    private final SecurityContextRepository contextRepo = new HttpSessionSecurityContextRepository();

    public AuthController(AuthenticationManager authManager) { this.authManager = authManager; }

    @PostMapping("/login")
    Map<String, Object> login(@RequestBody LoginForm f, HttpServletRequest req, HttpServletResponse res) {
        try {
            Authentication auth = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(f.email() == null ? "" : f.email().strip(), f.password() == null ? "" : f.password()));
            if (req.getSession(false) != null) req.changeSessionId();
            SecurityContext ctx = SecurityContextHolder.createEmptyContext();
            ctx.setAuthentication(auth);
            SecurityContextHolder.setContext(ctx);
            contextRepo.saveContext(ctx, req, res);
            return Map.of("email", auth.getName());
        } catch (AuthenticationException e) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "invalid_credentials");
        }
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
        return Map.of("email", auth.getName());
    }
}
