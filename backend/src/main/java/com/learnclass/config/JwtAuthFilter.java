package com.learnclass.config;

import com.learnclass.user.User;
import com.learnclass.user.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * AU-04.02 — JWT authentication filter (đặt trước UsernamePasswordAuthenticationFilter).
 *
 * 1. Đọc header "Authorization: Bearer <token>"; thiếu/malformed → không set auth
 * 2. jwtService.parse(token) — sai chữ ký / hết hạn / rác → JwtException → không set auth
 * 3. Load user theo claim username từ DB; không thấy → không set auth
 * 4. Claim tokenVersion phải khớp users.token_version hiện tại — lệch → không set auth
 *    (cơ chế vô hiệu hóa token cũ khi logout/đổi mật khẩu, U-12/U-20, NFR-02)
 * 5. Hợp lệ → set SecurityContext: principal = User entity, authority = ROLE_<role>
 *
 * Mọi trường hợp không set auth đều dẫn tới 401 JSON từ authenticationEntryPoint (AU-04.03).
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthFilter(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                Claims claims = jwtService.parse(token);
                String username = claims.get("username", String.class);
                Integer tokenVersionClaim = claims.get("tokenVersion", Integer.class);

                User user = username != null ? userRepository.findByUsername(username).orElse(null) : null;
                if (user != null && tokenVersionClaim != null && tokenVersionClaim.equals(user.getTokenVersion())) {
                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                            user, null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (JwtException | IllegalArgumentException e) {
                // Token không hợp lệ → để SecurityContext trống; entry point trả 401 JSON (AU-04.03)
            }
        }
        chain.doFilter(request, response);
    }
}
