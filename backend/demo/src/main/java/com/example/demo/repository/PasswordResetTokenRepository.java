package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.example.demo.model.PasswordResetToken;
import com.example.demo.model.client;

import jakarta.transaction.Transactional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Integer> {
    Optional<PasswordResetToken> findByToken(String token);

    @Modifying
    @Transactional
    void deleteByToken(String token);

    Optional<PasswordResetToken> findByClient(client client);

    @Modifying
    @Transactional
    @Query("delete from PasswordResetToken prt where prt.client.id = :clientId")
    // Dans PasswordResetTokenRepository
    void deleteByClientId(int clientId);

}
