package com.learnclass.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learnclass.common.DatabaseExceptions;
import com.learnclass.user.User;
import com.learnclass.user.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.persistence.PersistenceException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.TransactionException;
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
 * SUP-23: DB lỗi ở bước 3 không nói gì về phiên → trả thẳng 503. Nếu để exception thoát ra, request rơi sang
 * /error thành 401 và frontend sẽ xóa phiên cùng bản nháp quiz. Token hỏng vẫn 401 vì được loại từ bước 2.
 *
 * Mọi trường hợp không set auth đều dẫn tới 401 JSON từ authenticationEntryPoint (AU-04.03).
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public JwtAuthFilter(JwtService jwtService, UserRepository userRepository, ObjectMapper objectMapper) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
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
            } catch (DataAccessException | TransactionException | PersistenceException e) {
                if (DatabaseExceptions.isDatabaseUnavailable(e)) {
                    log.error("Database unavailable while authenticating a request", e);
                    SecurityConfig.writeError(response, objectMapper, 503, "SERVICE_UNAVAILABLE",
                            "Dịch vụ tạm thời không khả dụng, vui lòng thử lại sau");
                    return;
                }
                log.error("Unexpected database error while authenticating a request", e);
                SecurityConfig.writeError(response, objectMapper, 500, "INTERNAL_ERROR", "Lỗi hệ thống");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
