package com.learnclass.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learnclass.common.ApiError;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;

/**
 * Security wiring — AU-04.
 *
 * AU-04.01: public đúng 2 route POST /auth/register + POST /auth/login;
 *           mọi route khác yêu cầu authenticated.
 * AU-04.02: JwtAuthFilter chạy trước UsernamePasswordAuthenticationFilter.
 * AU-04.03: 401/403 trả JSON ApiError theo Spec §10.2 (ghi đè hành vi mặc định của Spring).
 *
 * Stateless sessions; CSRF off cho JSON API dùng JWT.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /** Shared BCrypt encoder — dùng chung cho register (AU-01) và login (AU-02). */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter,
                                           ObjectMapper objectMapper) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, "/auth/register", "/auth/login").permitAll()
                .anyRequest().authenticated()
            )
            .exceptionHandling(eh -> eh
                .authenticationEntryPoint((req, res, ex) ->
                        writeError(res, objectMapper, 401, "UNAUTHORIZED", "Phiên không hợp lệ hoặc đã hết hạn"))
                .accessDeniedHandler((req, res, ex) ->
                        writeError(res, objectMapper, 403, "FORBIDDEN", "Bạn không có quyền truy cập tài nguyên này"))
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    private static void writeError(HttpServletResponse res, ObjectMapper objectMapper,
                                   int status, String errorCode, String message) throws IOException {
        res.setStatus(status);
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(res.getWriter(), ApiError.of(status, errorCode, message));
    }
}
