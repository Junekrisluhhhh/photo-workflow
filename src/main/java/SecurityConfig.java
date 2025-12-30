package com.example.photoworkflow;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/images/**", "/css/**").permitAll() // Everyone can see photos
                        .requestMatchers("/upload", "/delete/**", "/edit/**").hasRole("ADMIN") // Only owner can edit
                        .anyRequest().authenticated()
                )
                .formLogin(login -> login.defaultSuccessUrl("/", true)) // Redirect to gallery after login
                .logout(logout -> logout.logoutSuccessUrl("/"));

        return http.build();
    }

    @Bean
    public InMemoryUserDetailsManager userDetailsService() {
        // Owner account ni diri!   
        UserDetails admin = User.withDefaultPasswordEncoder()
                .username("owner")
                .password("sony2025") // temporary password
                .roles("ADMIN")
                .build();
        return new InMemoryUserDetailsManager(admin);
    }
}