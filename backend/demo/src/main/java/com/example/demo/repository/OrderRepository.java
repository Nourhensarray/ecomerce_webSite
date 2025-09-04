package com.example.demo.repository;

import java.sql.Timestamp;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.model.Order;
import com.example.demo.model.SalesPerDayDTO;

public interface OrderRepository extends JpaRepository<Order, Long> {

        // Récupérer toutes les commandes sauf celles "en attente"
        List<Order> findByStatusNot(String status);

        @Query("SELECT o FROM Order o WHERE TRIM(LOWER(o.status)) <> 'en attente'")
        List<Order> findAllExceptPendingNormalized();

        // Anciennes commandes livrées à supprimer
        List<Order> findByStatusAndUpdatedAtBefore(String status, Timestamp date);

        // Statistiques globales
        @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status <> 'en attente'")
        Double getTotalSales();

        @Query("SELECT COUNT(o) FROM Order o WHERE o.status <> 'en attente'")
        Long countNonPendingOrders();

        // ✅ Fix: use o.user.id instead of o.userId
        @Query("SELECT COUNT(DISTINCT o.user.id) FROM Order o WHERE o.status <> 'en attente'")
        Long countDistinctCustomers();

        @Query("SELECT AVG(o.totalAmount) FROM Order o WHERE o.status <> 'en attente'")
        Double getAverageBasket();

        // Statistiques par jour avec Timestamp
        @Query("SELECT new com.example.demo.model.SalesPerDayDTO( " +
                        "CAST(o.updatedAt AS date), SUM(o.totalAmount), COUNT(o)) " +
                        "FROM Order o " +
                        "WHERE o.status <> 'en attente' AND o.updatedAt BETWEEN :start AND :end " +
                        "GROUP BY CAST(o.updatedAt AS date) " +
                        "ORDER BY CAST(o.updatedAt AS date)")
        List<SalesPerDayDTO> getDailySalesBetween(@Param("start") Timestamp start,
                        @Param("end") Timestamp end);

        // Commandes dans une période donnée sauf en attente
        @Query("SELECT o FROM Order o WHERE " +
                        "(o.updatedAt BETWEEN :start AND :end) " +
                        "AND o.status <> 'en attente'")
        List<Order> findByCreatedAtBetweenAndStatusNot(@Param("start") Timestamp start,
                        @Param("end") Timestamp end);

        // Variante avec Timestamp pour SalesPerDayDTO
        @Query("SELECT new com.example.demo.model.SalesPerDayDTO( " +
                        "CAST(o.createdAt AS date), SUM(o.totalAmount), COUNT(o)) " +
                        "FROM Order o " +
                        "WHERE o.status <> 'en attente' AND o.createdAt BETWEEN :start AND :end " +
                        "GROUP BY CAST(o.createdAt AS date) " +
                        "ORDER BY CAST(o.createdAt AS date)")
        List<SalesPerDayDTO> getSalesPerDayBetween(@Param("start") Timestamp start,
                        @Param("end") Timestamp end);
}
