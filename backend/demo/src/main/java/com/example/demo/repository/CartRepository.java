package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import com.example.demo.model.CartItem;

import jakarta.transaction.Transactional;

public interface CartRepository extends JpaRepository<CartItem, Long> {

        List<CartItem> findByUserId(int userId);

        Optional<CartItem> findByUserIdAndProductIdAndSize(
                        Integer userId, Long productId, String size);

        /** SUPPRIME réellement en base */
        @Modifying
        @Transactional
        void deleteByUserIdAndProductIdAndSize(
                        Integer userId, Long productId, String size);

        @Modifying
        @Transactional
        void deleteByUserId(Integer userId);
}
