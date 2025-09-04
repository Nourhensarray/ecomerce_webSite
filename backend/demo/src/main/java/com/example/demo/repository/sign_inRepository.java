package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.model.client;

@Repository

public interface sign_inRepository extends JpaRepository<client, Integer> {
    Optional<client> findByEmail(String email);
}
