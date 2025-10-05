package com.certificatemanagementsystem.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/student/**",  // Allow all student pages (login, dashboard, apply, etc.)
                    "/admin/**",    // Allow all admin pages (login, dashboard, etc.)
                    "/css/**",      // Allow CSS styling
                    "/images/**"    // Allow logo.png and other images
                ).permitAll()
                .anyRequest().authenticated()  // Anything else requires login (optional)
            )
            .formLogin(login -> login
                    .loginPage("/student/login") // This is your custom login page
                    .loginProcessingUrl("/invalid-url") // Prevent Spring from intercepting /student/login
                    .permitAll()
            )
            .logout(logout -> logout
                    .logoutUrl("/logout")
                    .logoutSuccessUrl("/student/login?logout")
                    .permitAll()
            )
            .csrf(csrf -> csrf.disable()); // Disable CSRF for now (ok for development)

        return http.build();
    }
}

