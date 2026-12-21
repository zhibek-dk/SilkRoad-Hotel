package com.example.demo.controller;

import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.example.demo.model.Receptionist;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig implements org.springframework.web.servlet.config.annotation.WebMvcConfigurer {
    @Override
    public void addViewControllers(org.springframework.web.servlet.config.annotation.ViewControllerRegistry registry) {
        registry.addRedirectViewController("/login", "/login.html");
        registry.addRedirectViewController("/reservations", "/booking.html");
        registry.addRedirectViewController("/reservations.html", "/booking.html");
    }

    @Bean
    InMemoryUserDetailsManager accounts(@Value("${hotel.password}") String password) {
        var admin = new Receptionist("admin", "{bcrypt}" + new BCryptPasswordEncoder().encode(password));
        return new InMemoryUserDetailsManager(admin);
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/admin.html", "/api/admin/**", "/rooms", "/rooms/**").hasRole("ADMIN")
                .anyRequest().permitAll())
                .formLogin(login -> login
                        .loginPage("/login.html")
                        .loginProcessingUrl("/login")
                        .failureUrl("/login.html?error")
                        .defaultSuccessUrl("/admin.html", true)
                        .permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/")).build();
    }
}
