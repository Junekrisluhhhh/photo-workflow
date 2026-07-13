package com.example.photoworkflow;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf
                // Disable CSRF for the reorder API so fetch() calls work without a token.
                // All other POST endpoints (form submissions) could use CSRF, but we
                // disable globally here for simplicity. Re-enable in production if needed.
                .disable()
            )
            .authorizeHttpRequests(auth -> auth
                // Public: portfolio gallery, individual images, static assets
                .requestMatchers("/", "/photo/**", "/uploads/**", "/css/**", "/js/**", "/images/**").permitAll()
                // Public: login page
                .requestMatchers("/login").permitAll()
                // Admin-only: management panel, upload, edit, delete, reorder API
                .requestMatchers("/admin", "/upload", "/edit/**", "/delete/**", "/api/reorder").hasRole("ADMIN")
                // JSON API is public (read-only data, no secrets)
                .requestMatchers("/api/photos").permitAll()
                // Everything else requires authentication
                .anyRequest().authenticated()
            )
            .formLogin(login -> login
                .loginPage("/login")
                .defaultSuccessUrl("/admin", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/")
                .permitAll()
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public InMemoryUserDetailsManager userDetailsService() {
        String username = System.getenv().getOrDefault("ADMIN_USERNAME", "june");
        String rawPassword = System.getenv("ADMIN_PASSWORD");

        if (rawPassword == null || rawPassword.isBlank()) {
            // ⚠ DEVELOPMENT FALLBACK ONLY — set ADMIN_PASSWORD env var before deploying publicly!
            rawPassword = "123";
            System.err.println("WARNING: ADMIN_PASSWORD environment variable is not set. " +
                               "Using insecure fallback password. Set ADMIN_PASSWORD before deployment.");
        }

        UserDetails admin = User.builder()
                .username(username)
                .password(passwordEncoder().encode(rawPassword))
                .roles("ADMIN")
                .build();

        return new InMemoryUserDetailsManager(admin);
    }
}
