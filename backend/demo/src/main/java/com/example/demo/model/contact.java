package com.example.demo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class contact {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idc;

    private String name;
    private String email;
    private String subject;
    private String message;
    private int rating;
    private String evaluation;

    public contact() {
    }

    public contact(String name, String email, String subject, String message, int rating, String evaluation) {
        this.name = name;
        this.email = email;
        this.subject = subject;
        this.message = message;
        this.rating = rating;
        this.evaluation = evaluation;
    }

    // Getters & Setters
    public Long getId() {
        return idc;
    }

    public void setId(Long id) {
        this.idc = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getEvaluation() {
        return evaluation;
    }

    public void setEvaluation(String evaluation) {
        this.evaluation = evaluation;
    }
}
