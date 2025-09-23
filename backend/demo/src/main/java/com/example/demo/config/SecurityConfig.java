package com.example.demo.config;

import com.example.demo.model.JwtAuthFilter; // <-- garde ton import réel du filtre JWT
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /* -------------------------------------------------------------- */
    /* 1) CORS : autorise le front sur localhost:3000 (ajoute 3001 si besoin) */
    /* -------------------------------------------------------------- */
    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(List.of(
                "http://localhost:3000"
        // , "http://localhost:3001" // <- décommente si tu as un 2e front
        ));
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("*"));
        cors.setAllowCredentials(true); // cookies/Authorization si nécessaire

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cors);
        return new CorsFilter(source);
    }

    /* -------------------------------------------------------------- */
    /* 2) Chaîne de filtres Spring Security (JWT + règles d'accès) */
    /* -------------------------------------------------------------- */
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthFilter jwtAuthFilter) throws Exception {

        http
                /* Active CORS (le bean CorsFilter ci-dessus gère la config) + désactive CSRF */
                .cors(cors -> {
                })
                .csrf(csrf -> csrf.disable())

                /* Stateless : pas de session serveur */
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                /* Règles d'autorisation (reprend exactement tes matchers) */
                .authorizeHttpRequests(auth -> auth
                        // Endpoints publics
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/client/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/products/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/blogs/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/orders/**").permitAll() // accès public pour GET
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/contact").permitAll()

                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/client/forgot-password").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/client/reset-password").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/product/search").permitAll()

                        // *** AJOUT : Autoriser toutes les opérations CRUD sur les produits ***
                        .requestMatchers(HttpMethod.POST, "/api/products/**").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/products/**").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/api/products/**").permitAll()

                        // *** AJOUT : Autoriser temporairement les opérations admin sur les commandes
                        // ***
                        .requestMatchers(HttpMethod.PUT, "/api/orders/**").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/api/orders/**").permitAll()

                        // Toute autre requête nécessite authentification
                        .anyRequest().authenticated())

                /* Ajout du filtre JWT avant UsernamePasswordAuthenticationFilter */
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)

                /* Désactivation des mécanismes non utilisés */
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .logout(lg -> lg.disable());

        return http.build();
    }

    /* -------------------------------------------------------------- */
    /* 3) PasswordEncoder : BCrypt */
    /* -------------------------------------------------------------- */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}