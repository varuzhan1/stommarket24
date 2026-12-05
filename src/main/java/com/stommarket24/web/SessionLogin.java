package com.stommarket24.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;

/** Authenticates and stores the result in the HTTP session; a new session id is issued (no session fixation). */
@Component
public class SessionLogin {
    private final AuthenticationManager authManager;
    private final SecurityContextRepository contextRepo = new HttpSessionSecurityContextRepository();

    public SessionLogin(AuthenticationManager authManager) { this.authManager = authManager; }

    public Authentication login(String email, String password, HttpServletRequest req, HttpServletResponse res) {
        try {
            Authentication auth = authManager.authenticate(new UsernamePasswordAuthenticationToken(
                    email == null ? "" : email.strip(), password == null ? "" : password));
            if (req.getSession(false) != null) req.changeSessionId();
            SecurityContext ctx = SecurityContextHolder.createEmptyContext();
            ctx.setAuthentication(auth);
            SecurityContextHolder.setContext(ctx);
            contextRepo.saveContext(ctx, req, res);
            return auth;
        } catch (AuthenticationException e) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "invalid_credentials");
        }
    }
}
