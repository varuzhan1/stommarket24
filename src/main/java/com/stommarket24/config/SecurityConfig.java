package com.stommarket24.config;

import com.stommarket24.domain.AccountType;
import com.stommarket24.domain.AppUser;
import com.stommarket24.service.PhoneVerificationService;
import com.stommarket24.repo.AdminUserRepository;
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

import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // JSON API used only by our own pages; the session cookie is SameSite=Strict.
            .csrf(AbstractHttpConfigurer::disable)
            .cors(c -> {})
            .authorizeHttpRequests(a -> a
                .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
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
    UserDetailsService userDetailsService(AdminUserRepository admins, AppUserRepository users) {
        // Admins: ROLE_ADMIN. Customers: ROLE_USER (+ ROLE_CLINIC_OWNER). Clinic roles (owner/doctor) are per clinic
        // and are checked in ClinicService against the database on every request.
        // Customers sign in with e-mail or phone number (phones are unique); admins with e-mail.
        return login -> {
            String phone = login.contains("@") ? null : PhoneVerificationService.normalize(login);
            String email = phone == null ? login : users.findByPhone(phone).map(AppUser::getEmail).orElse(login);
            return admins.findByEmailIgnoreCase(email)
                .map(a -> User.withUsername(a.getEmail()).password(a.getPasswordHash()).roles("ADMIN").build())
                .or(() -> users.findByEmailIgnoreCase(email).map(u -> User.withUsername(u.getEmail()).password(u.getPasswordHash())
                        .roles(u.getAccountType() == AccountType.CLINIC_OWNER ? new String[]{"USER", "CLINIC_OWNER"} : new String[]{"USER"})
                        .build()))
                .orElseThrow(() -> new UsernameNotFoundException(login));
        };
    }

    @Bean
    AuthenticationManager authenticationManager(UserDetailsService uds, PasswordEncoder encoder) {
        DaoAuthenticationProvider p = new DaoAuthenticationProvider(uds);
        p.setPasswordEncoder(encoder);
        return new ProviderManager(p);
    }
}
