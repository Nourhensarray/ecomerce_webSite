package com.example.demo.model;

import com.example.demo.repository.sign_inRepository;
import com.example.demo.service.TokenBlacklistService;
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
                ) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            try {
                String email = jwtUtil.extractUsername(token);

                if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    var userOpt = clientRepo.findByEmail(email);

                    if (userOpt.isEmpty() || !jwtUtil.validateToken(token, email) || blacklistService.isBlacklisted(token)) {
                        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token invalide ou utilisateur introuvable");
                        return;
                    }

                    var user = userOpt.get();
                    List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_CLIENT"));

                    UsernamePasswordAuthenticationToken authToken =
    new UsernamePasswordAuthenticationToken(user, null, authorities);
SecurityContextHolder.getContext().setAuthentication(authToken);


                }

            } catch (JwtException | IllegalArgumentException ex) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "JWT invalide");
                return;
            }
        } else {
            // Endpoint sécurisé sans token
            if (!path.startsWith("/api/public") && !path.startsWith("/api/cart")) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authorization header manquant");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}
