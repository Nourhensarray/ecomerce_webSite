//a des raisons de test j ai pas fait l encoder(il est mis en commentaires)
package com.example.demo.controller;

import java.util.Map;
import java.util.HashMap;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
//import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.model.JwtUtil;
import com.example.demo.model.client;
import com.example.demo.repository.sign_inRepository;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/client")
public class SignInController {
    // @Autowired
    // private PasswordEncoder passwordEncoder;

    @Autowired
    private sign_inRepository clientRepository;
    @Autowired
    private JwtUtil jwtUtil; // ✅ use this instead of static call

    @PostMapping("/signin")
    public ResponseEntity<?> signin(@RequestBody Map<String, String> request) {
        System.out.println("✅ BACKEND: /signin endpoint hit");
        /* ---------- 1. Validation des champs ---------- */
        String email = Optional.ofNullable(request.get("email")).orElse("").trim();
        String password = Optional.ofNullable(request.get("password")).orElse("").trim();

        if (email.isEmpty())
            return bad("Email is required");
        if (password.isEmpty())
            return bad("Password is required");

        /* ---------- 2. Récupération de l’utilisateur ---------- */
        client user = clientRepository.findByEmail(email)
                .orElse(null);

        if (user == null)
            return unauthorized("Email not found, please sign up");

        /* ---------- 3. Vérif. du mot de passe (en clair pour l'instant) ---------- */
        // if (!passwordEncoder.matches(password, user.getpassword())) {
        // return unauthorized("Invalid password");
        // }
        if (!password.equals(user.getpassword()))
            return unauthorized("Invalid password");

        /* ---------- 4. Vérif. du type d’utilisateur ---------- */
        String userType = user.gettype();
        if (userType == null || userType.isBlank())
            return forbidden("User type unknown");

        /* ---------- 5. Génération du JWT ---------- */
        String token;
        try {
            token = jwtUtil.generateToken(user.getemail());
            System.out.println("JWT = " + token);
        } catch (Exception e) {
            e.printStackTrace();
            return serverError("Token generation failed", e);
        }

        /* ---------- 6. Construction d’un user “safe” sans mot de passe ---------- */
        Map<String, Object> safeUser = Map.of(
                "id", user.getid(),
                "email", user.getemail(),
                "address", user.getAddress(),
                "name", user.getname(),
                "type", userType,
                "gender", user.getgender() // orthographe corrigée
        );

        /* ---------- 7. Calcul de la redirection ---------- */
        String redirectTo = switch (userType.toLowerCase()) {
            case "client" -> "home";
            case "admin" -> "admin";
            default -> null; // improbable après la vérif précédente
        };

        /* ---------- 8. Réponse OK ---------- */
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("message", "Login successful");
        responseBody.put("redirectTo", redirectTo);
        responseBody.put("user", safeUser);
        responseBody.put("token", token);
        return ResponseEntity.ok(responseBody);
    }

    /*
     * ========================================================================
     * Méthodes utilitaires privées
     * =====================================================================
     */
    private ResponseEntity<Map<String, String>> bad(String msg) {
        return ResponseEntity.badRequest().body(Map.of("message", msg));
    }

    private ResponseEntity<Map<String, String>> unauthorized(String msg) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", msg));
    }

    private ResponseEntity<Map<String, String>> forbidden(String msg) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", msg));
    }

    private ResponseEntity<Map<String, String>> serverError(String msg, Exception e) {
        return ResponseEntity.internalServerError()
                .body(Map.of("message", msg, "error", e.getMessage()));
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody client newClient) {
        // Check if email already exists
        if (clientRepository.findByEmail(newClient.getemail()).isPresent()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Email is already registered"));
        }

        // Hash the password before saving
        // String rawPassword = newClient.getpassword();
        // String encodedPassword = passwordEncoder.encode(rawPassword);

        newClient.setpassword(newClient.getpassword());

        client savedClient = clientRepository.save(newClient);

        return ResponseEntity.ok(Map.of("message", "User registered successfully", "user", savedClient));
    }

}
