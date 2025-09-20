package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.CartItem;

public interface CartRepository extends JpaRepository<CartItem, Long> {

    /**
     * Trouve tous les items du panier pour un utilisateur donné
     * @param userId L'identifiant de l'utilisateur
     * @return Liste des items du panier
     */
    List<CartItem> findByUserId(int userId);

    /**
     * Trouve un item spécifique du panier par utilisateur, produit et taille
     * @param userId L'identifiant de l'utilisateur
     * @param productId L'identifiant du produit
     * @param size La taille du produit
     * @return Optional contenant l'item s'il existe
     */
    Optional<CartItem> findByUserIdAndProductIdAndSize(
            Integer userId, Long productId, String size);

    /**
     * Supprime un item spécifique du panier
     * @param userId L'identifiant de l'utilisateur
     * @param productId L'identifiant du produit
     * @param size La taille du produit
     * @return Le nombre d'entités supprimées
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM CartItem c WHERE c.userId = :userId AND c.productId = :productId AND c.size = :size")
    int deleteByUserIdAndProductIdAndSize(
            @Param("userId") Integer userId, 
            @Param("productId") Long productId, 
            @Param("size") String size);

    /**
     * Supprime tous les items du panier pour un utilisateur
     * @param userId L'identifiant de l'utilisateur
     * @return Le nombre d'entités supprimées
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM CartItem c WHERE c.userId = :userId")
    int deleteByUserId(@Param("userId") Integer userId);

    /**
     * Trouve tous les items du panier pour un utilisateur avec un produit spécifique
     * @param userId L'identifiant de l'utilisateur
     * @param productId L'identifiant du produit
     * @return Liste des items correspondants
     */
    List<CartItem> findByUserIdAndProductId(Integer userId, Long productId);

    /**
     * Compte le nombre d'items dans le panier d'un utilisateur
     * @param userId L'identifiant de l'utilisateur
     * @return Le nombre d'items dans le panier
     */
    @Query("SELECT COUNT(c) FROM CartItem c WHERE c.userId = :userId")
    long countByUserId(@Param("userId") Integer userId);

    /**
     * Calcule le total du panier pour un utilisateur
     * @param userId L'identifiant de l'utilisateur
     * @return Le montant total du panier
     */
    @Query("SELECT COALESCE(SUM(c.quantity * c.unitPrice), 0.0) FROM CartItem c WHERE c.userId = :userId")
    Double calculateCartTotal(@Param("userId") Integer userId);

    /**
     * Vérifie si un utilisateur a des items dans son panier
     * @param userId L'identifiant de l'utilisateur
     * @return true si le panier contient des items
     */
    boolean existsByUserId(Integer userId);

    /**
     * Trouve tous les items du panier avec une quantité supérieure à une valeur donnée
     * @param userId L'identifiant de l'utilisateur
     * @param minQuantity La quantité minimale
     * @return Liste des items correspondants
     */
    @Query("SELECT c FROM CartItem c WHERE c.userId = :userId AND c.quantity > :minQuantity")
    List<CartItem> findByUserIdAndQuantityGreaterThan(
            @Param("userId") Integer userId, 
            @Param("minQuantity") int minQuantity);

    /**
     * Met à jour la quantité d'un item spécifique du panier
     * @param userId L'identifiant de l'utilisateur
     * @param productId L'identifiant du produit
     * @param size La taille du produit
     * @param newQuantity La nouvelle quantité
     * @return Le nombre d'entités mises à jour
     */
    @Modifying
    @Transactional
    @Query("UPDATE CartItem c SET c.quantity = :newQuantity WHERE c.userId = :userId AND c.productId = :productId AND c.size = :size")
    int updateQuantityByUserIdAndProductIdAndSize(
            @Param("userId") Integer userId,
            @Param("productId") Long productId,
            @Param("size") String size,
            @Param("newQuantity") int newQuantity);
}