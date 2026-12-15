package com.stommarket24.config;

import com.stommarket24.domain.AccountType;
import com.stommarket24.domain.AppUser;
import com.stommarket24.domain.Role;
import com.stommarket24.service.PhoneVerificationService;
import com.stommarket24.repo.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, AdminAccess adminAccess) throws Exception {
        http
            // JSON API used only by our own pages; the session cookie is SameSite=Strict.
            .csrf(AbstractHttpConfigurer::disable)
            .cors(c -> {})
            .authorizeHttpRequests(a -> a
                // Role-based access: one sign-in for everybody; the admin panel and its API need the ADMIN role,
                // re-checked against the database on every request (see AdminAccess).
                .requestMatchers("/api/v1/admin/**", "/admin/index.html").access(adminAccess)
                .requestMatchers("/api/v1/account/register").permitAll()
                .requestMatchers("/api/v1/account/**", "/api/v1/clinics/**").hasRole("USER")
                .anyRequest().permitAll())
            .exceptionHandling(e -> e
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                .accessDeniedHandler((req, res, ex) -> {
                    res.setStatus(403);
                    res.setContentType("application/json");
                    res.getWriter().write("{\"error\":\"forbidden\"}");
                }))
            .formLogin(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)
            .logout(AbstractHttpConfigurer::disable);
        return http.build();
    }

    /** CORS for extra browser origins from app.cors.allowed-origins (native mobile apps don't need it). */
    @Bean
    CorsConfigurationSource corsConfigurationSource(@Value("${app.cors.allowed-origins:}") List<String> origins) {
        CorsConfiguration c = new CorsConfiguration();
        c.setAllowedOrigins(origins.stream().map(String::trim).filter(o -> !o.isEmpty()).toList());
        c.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        c.setAllowedHeaders(List.of("*"));
        c.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource src = new UrlBasedCorsConfigurationSource();
        src.registerCorsConfiguration("/api/**", c);
        return src;
    }

    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    UserDetailsService userDetailsService(AppUserRepository users) {
        // One account table, one sign-in. Every account: ROLE_USER (+ ROLE_CLINIC_OWNER by account type) plus its roles
        // from app_user_role (ROLE_ADMIN). Clinic roles (owner/doctor) are per clinic and are checked in ClinicService.
        // Sign-in with e-mail (or the admin's plain login such as "admin") or phone number (phones are unique).
        return login -> {
            String phone = login.contains("@") ? null : PhoneVerificationService.normalize(login);
            String email = phone == null ? login : users.findByPhone(phone).map(AppUser::getEmail).orElse(login);
            return users.findByEmailIgnoreCase(email).map(u -> User.withUsername(u.getEmail()).password(u.getPasswordHash())
                        .authorities(authorities(u)).build())
                .orElseThrow(() -> new UsernameNotFoundException(login));
        };
    }

    static List<SimpleGrantedAuthority> authorities(AppUser u) {
        List<SimpleGrantedAuthority> list = new ArrayList<>();
        list.add(new SimpleGrantedAuthority("ROLE_USER"));
        if (u.getAccountType() == AccountType.CLINIC_OWNER) list.add(new SimpleGrantedAuthority("ROLE_CLINIC_OWNER"));
        for (Role r : u.getRoles()) list.add(new SimpleGrantedAuthority("ROLE_" + r.name()));
        return list;
    }

    @Bean
    AuthenticationManager authenticationManager(UserDetailsService uds, PasswordEncoder encoder) {
        DaoAuthenticationProvider p = new DaoAuthenticationProvider(uds);
        p.setPasswordEncoder(encoder);
        return new ProviderManager(p);
    }
}
