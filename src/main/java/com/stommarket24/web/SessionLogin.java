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

import java.util.function.Function;

/** Authenticates and stores the result in the HTTP session; a new session id is issued (no session fixation). */
@Component
public class SessionLogin {
    private final AuthenticationManager authManager;
    private final SecurityContextRepository contextRepo = new HttpSessionSecurityContextRepository();

    public SessionLogin(AuthenticationManager authManager) { this.authManager = authManager; }

    public Authentication login(String email, String password, HttpServletRequest req, HttpServletResponse res) {
        return login(email, password, req, res, a -> null);
    }

    /** As above; {@code refuse} may return an error to reject a valid account (nothing is stored in the session then). */
    public Authentication login(String email, String password, HttpServletRequest req, HttpServletResponse res,
                                Function<Authentication, ApiException> refuse) {
        Authentication auth;
        try {
            auth = authManager.authenticate(new UsernamePasswordAuthenticationToken(
                    email == null ? "" : email.strip(), password == null ? "" : password));
        } catch (AuthenticationException e) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "invalid_credentials");
        }
        ApiException refused = refuse.apply(auth);
        if (refused != null) throw refused;
        if (req.getSession(false) != null) req.changeSessionId();
        SecurityContext ctx = SecurityContextHolder.createEmptyContext();
        ctx.setAuthentication(auth);
        SecurityContextHolder.setContext(ctx);
        contextRepo.saveContext(ctx, req, res);
        return auth;
    }
}
