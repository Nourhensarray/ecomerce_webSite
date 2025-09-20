package com.example.demo.controller;

import com.example.demo.service.TokenBlacklistService; // ✅ Correct import
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final TokenBlacklistService blacklistService;

    public AuthController(TokenBlacklistService blacklistService) {
        this.blacklistService = blacklistService;
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            blacklistService.blacklist(token); // ✅ actually blacklist the token
        }
        return ResponseEntity.ok().build();
    }
}
