package com.example.demo.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.newsletter;
import com.example.demo.repository.newsletterrepository;

@CrossOrigin(origins = "http://localhost:3000")

@RestController
@RequestMapping("/api/newsletter")
public class newslettercontroller {

    @Autowired
    private newsletterrepository newsletterrepository;

    @PostMapping("/subscribe")
    public ResponseEntity<String> subscribe(@RequestBody Map<String, String> request) {
        String email = request.get("email");

        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest().body("Email is required");
        }

        if (newsletterrepository.existsByEmail(email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already subscribed");
        }

        newsletterrepository.save(new newsletter(email));
        return ResponseEntity.ok("Subscribed successfully");
    }
}
