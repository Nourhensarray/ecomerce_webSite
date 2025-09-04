package com.example.demo.repository;

import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.newsletter;

@Repository
public interface newsletterrepository extends JpaRepository<newsletter, Long> {
    boolean existsByEmail(String email);

}
