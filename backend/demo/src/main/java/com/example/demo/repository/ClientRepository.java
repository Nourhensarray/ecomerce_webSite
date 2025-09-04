package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.client;

public interface ClientRepository extends JpaRepository<client, Integer> {

    // Find a client by email (used in forgot-password flow)
    Optional<client> findByEmail(String email);

    // Optional: Check if a client with the given email exists
    boolean existsByEmail(String email);

}
