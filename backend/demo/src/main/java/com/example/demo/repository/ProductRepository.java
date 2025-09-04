package com.example.demo.repository;

import com.example.demo.model.product;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<product, Long> {

    // Recherche par nom ou détails
    List<product> findByNameContainingIgnoreCaseOrDetailContainingIgnoreCase(String name, String detail);

    // Mise à jour du stock
    @Modifying
    @Query("UPDATE product p SET p.qtedispo = p.qtedispo + :quantity WHERE p.id = :productId")
    void updateStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);
}
