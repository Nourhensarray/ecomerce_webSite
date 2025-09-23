package com.example.demo.model; // ← dossier dédié conseillé

import com.example.demo.service.TokenBlacklistService;
import com.example.demo.repository.sign_inRepository;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private sign_inRepository clientRepo;

    @Autowired
    private TokenBlacklistService blacklistService;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getServletPath();

        // Routes publiques à ignorer
        if (path.startsWith("/api/products")
                || path.startsWith("/api/product/search")
                || path.startsWith("/api/blogs")
                || path.startsWith("/api/contact")
                || path.startsWith("/api/client")
                || path.startsWith("/api/admin/orders")) {
            // <-- ajoute ici /api/orders
            System.out.println("[JWT] Public route bypassed: " + path);
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        System.out.println("Authorization header = " + authHeader);

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            try {

                String email = jwtUtil.extractUsername(token);
                System.out.println("Email from JWT = " + email);

                if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    client user = clientRepo.findByEmail(email).orElse(null);
                    if (user == null) {
                        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "User not found");
                        return;
                    }

                    if (!jwtUtil.validateToken(token, email)) {
                        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid token");
                        return;
                    }

                    if (blacklistService.isBlacklisted(token)) {
                        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token revoked");
                        return;
                    }

                    List<SimpleGrantedAuthority> auths = List.of(new SimpleGrantedAuthority("ROLE_CLIENT"));
                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(email, null,
                            auths);
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }

            } catch (JwtException | IllegalArgumentException ex) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid JWT");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}
