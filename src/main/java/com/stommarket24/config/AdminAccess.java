package com.stommarket24.config;

import com.stommarket24.domain.Role;
import com.stommarket24.repo.AppUserRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

/**
 * The one rule for the admin panel: the session must carry ROLE_ADMIN <b>and</b> the account must still hold the ADMIN
 * role in the database. The second check means taking the role away (or deleting the account) closes the panel at
 * once, even for sessions that signed in before. Used for /api/v1/admin/** and the panel page itself.
 */
@Component
public class AdminAccess implements AuthorizationManager<RequestAuthorizationContext> {
    private final AppUserRepository users;

    public AdminAccess(AppUserRepository users) { this.users = users; }

    public boolean isAdmin(Authentication a) {
        if (a == null || a instanceof AnonymousAuthenticationToken || !a.isAuthenticated()) return false;
        if (a.getAuthorities().stream().noneMatch(g -> "ROLE_ADMIN".equals(g.getAuthority()))) return false;
        return users.findByEmailIgnoreCase(a.getName()).map(u -> u.hasRole(Role.ADMIN)).orElse(false);
    }

    @Override
    public AuthorizationDecision check(Supplier<Authentication> auth, RequestAuthorizationContext ctx) {
        return new AuthorizationDecision(isAdmin(auth.get()));
    }
}
