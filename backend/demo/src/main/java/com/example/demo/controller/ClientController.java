package com.example.demo.controller;

// Pour tests, l’encodeur est commenté
import com.example.demo.service.EmailService;
import com.example.demo.model.PasswordResetToken;
import com.example.demo.model.client;
import com.example.demo.repository.ClientRepository;
import com.example.demo.repository.PasswordResetTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
//import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/client")
@CrossOrigin(origins = "http://localhost:3000") // Ajustez si nécessaire
public class ClientController {

    @Autowired
    private EmailService emailService;
    // @Autowired
    // private PasswordEncoder passwordEncoder;
    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Transactional
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        System.out.println("[DEBUG] forgotPassword appelé avec email : " + email);

        if (email == null || email.isBlank()) {
            System.out.println("[DEBUG] Email manquant ou vide");
            return ResponseEntity.badRequest().body(Map.of("message", "L'email est requis"));
        }

        Optional<client> userOpt = clientRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            System.out.println("[DEBUG] Email non trouvé dans la base, mais retour d'un message générique");
            return ResponseEntity
                    .ok(Map.of("message", "Si votre email est enregistré, vous recevrez un lien de réinitialisation"));
        }

        client user = userOpt.get();
        System.out.println("[DEBUG] Utilisateur trouvé : " + user.getemail() + ", suppression des anciens tokens...");

        // Supprimer l'ancien token pour ce client s'il existe
        tokenRepository.deleteByClientId(user.getid());

        // Générer un token
        String token = UUID.randomUUID().toString();
        LocalDateTime expiryDate = LocalDateTime.now().plusHours(1); // Expire dans 1 heure

        // Créer et sauvegarder le nouveau token
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(token);
        resetToken.setClient(user);
        resetToken.setExpiryDate(expiryDate);
        tokenRepository.save(resetToken);
        System.out.println("[DEBUG] Nouveau token de réinitialisation généré et sauvegardé : " + token);

        // Envoyer l'email avec le lien de réinitialisation
        String resetLink = "http://localhost:3000/reset-password?token=" + token;
        String emailBody = "Bonjour " + user.getname() + ",\n\n" +
                "Vous avez demandé une réinitialisation de mot de passe. Cliquez sur le lien ci-dessous pour réinitialiser votre mot de passe :\n"
                +
                resetLink + "\n\n" +
                "Si vous n'avez pas fait cette demande, veuillez ignorer ce message.\n\n" +
                "Cordialement,\nVotre entreprise";

        try {
            System.out.println("[DEBUG] Envoi de l'email de réinitialisation à : " + user.getemail());
            emailService.sendEmail(user.getemail(), "Demande de réinitialisation de mot de passe", emailBody);
            System.out.println("[DEBUG] Email envoyé avec succès");
        } catch (Exception e) {
            System.out.println("[ERREUR] Échec de l'envoi de l'email de réinitialisation");
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Échec de l'envoi de l'email de réinitialisation"));
        }

        return ResponseEntity
                .ok(Map.of("message", "Si votre email est enregistré, vous recevrez un lien de réinitialisation"));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        String token = request.get("token");
        String newPassword = request.get("password");

        System.out.println("[DEBUG] resetPassword appelé avec token : " + token);

        if (token == null || token.isBlank() || newPassword == null || newPassword.isBlank()) {
            System.out.println("[DEBUG] Token ou nouveau mot de passe manquant");
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Le token et le nouveau mot de passe sont requis"));
        }

        Optional<PasswordResetToken> resetTokenOpt = tokenRepository.findByToken(token);
        if (resetTokenOpt.isEmpty()) {
            System.out.println("[DEBUG] Token non trouvé dans la base : " + token);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Token invalide"));
        }

        PasswordResetToken resetToken = resetTokenOpt.get();

        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            System.out.println("[DEBUG] Token expiré : " + token);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Token expiré"));
        }

        client user = resetToken.getClient();
        System.out.println("[DEBUG] Réinitialisation du mot de passe pour l'utilisateur : " + user.getemail());

        // String encoded = passwordEncoder.encode(newPassword);
        // user.setpassword(encoded);
        user.setpassword(user.getpassword());
        clientRepository.save(user);

        // Invalider le token
        tokenRepository.delete(resetToken);
        System.out.println("[DEBUG] Token invalidé : " + token);

        return ResponseEntity.ok(Map.of("message", "Le mot de passe a été réinitialisé avec succès"));
    }
}
