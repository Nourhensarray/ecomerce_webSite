package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.contact;
import com.example.demo.repository.contactRepository;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:3000") // Port de React
public class contactController {

    @Autowired
    private contactRepository repo;

    @PostMapping("/contact")
    public ResponseEntity<String> receiveMessage(@RequestBody contact msg) {
        System.out.println(">>> /api/contact CALLED");
        int rating = msg.getRating();
        String eval;
        if (rating <= 1) {
            eval = "negative";
        } else if (rating <= 3) {
            eval = "moyen";
        } else {
            eval = "positive";
        }

        msg.setEvaluation(eval);
        repo.save(msg);
        return ResponseEntity.ok("Message reçu !");
    }
}
