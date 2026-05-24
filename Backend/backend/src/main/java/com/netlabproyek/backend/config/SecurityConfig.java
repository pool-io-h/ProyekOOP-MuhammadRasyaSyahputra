package com.netlabproyek.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Konfigurasi ini membuka jalur khusus untuk endpoint /api/auth/**
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable) // Matikan CSRF untuk API berbasis JSON/Game
                .authorizeHttpRequests(auth -> auth
                        // Tambahkan jalur /api/matches/** agar bisa diakses publik sementara waktu
                        .requestMatchers("/api/auth/**", "/api/matches", "/api/matches/**").permitAll()
                        .anyRequest().authenticated()
                );
        return http.build();
    }

    // Bean untuk mengenkripsi password dengan algoritma BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}