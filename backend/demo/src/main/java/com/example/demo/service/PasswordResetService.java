package com.example.demo.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.demo.model.client;
import com.example.demo.model.PasswordResetToken;
import com.example.demo.repository.PasswordResetTokenRepository;

@Service
public class PasswordResetService {

    private static final Duration TOKEN_TTL = Duration.ofMinutes(30);

    private final PasswordResetTokenRepository tokenRepo;
    private final EmailService emailService; // ton wrapper JavaMail

    public PasswordResetService(PasswordResetTokenRepository tokenRepo,
            EmailService emailService) {
        this.tokenRepo = tokenRepo;
        this.emailService = emailService;
    }

    /* -------- 1. Génération du token + e‑mail -------- */
    public void generateResetToken(client c) {

        // Supprimer l’ancien token du même utilisateur
        tokenRepo.deleteByClientId(c.getid());

        // Créer un nouveau token
        String rawToken = UUID.randomUUID().toString();

        PasswordResetToken prt = new PasswordResetToken();
        prt.setToken(rawToken);
        prt.setClient(c);
        prt.setExpiryDate(LocalDateTime.now().plus(TOKEN_TTL));

        tokenRepo.save(prt);

        // Envoyer l’e‑mail
        String link = "http://localhost:5173/reset-password?token=" + rawToken;
        String subject = "Réinitialisation de votre mot de passe";
        String body = """
                Bonjour %s,

                Cliquez sur le lien ci‑dessous pour réinitialiser votre mot de passe :
                %s

                Ce lien expirera dans 30 minutes.

                — Votre application
                """.formatted(c.getname(), link);

        emailService.sendEmail(c.getemail(), subject, body);
    }

    /* -------- 2. Validation du token -------- */
    public client validateToken(String token) {
        PasswordResetToken prt = tokenRepo.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid token"));

        if (prt.getExpiryDate().isBefore(LocalDateTime.now()))
            throw new RuntimeException("Token expired");

        return prt.getClient();
    }

    /* -------- 3. Consommation du token -------- */
    public void consumeToken(String token) {
        tokenRepo.deleteByToken(token);
    }
}
