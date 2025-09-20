package com.example.demo.repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Order;
import com.example.demo.model.SalesPerDayDTO;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // 🔹 Basic filtering
    List<Order> findByStatusNot(String status);

    @Query("SELECT o FROM Order o WHERE TRIM(LOWER(o.status)) <> TRIM(LOWER(:status))")
    List<Order> findAllExceptStatus(@Param("status") String status);

    List<Order> findByStatusAndUpdatedAtBefore(String status, Timestamp date);

    // 🔹 Sales metrics
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status <> :status")
    Double getTotalSales(@Param("status") String excludedStatus);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.status <> :status")
    Long countNonPendingOrders(@Param("status") String excludedStatus);

    @Query("SELECT COUNT(DISTINCT o.user.id) FROM Order o WHERE o.status <> :status")
    Long countDistinctCustomers(@Param("status") String excludedStatus);

    @Query("SELECT AVG(o.totalAmount) FROM Order o WHERE o.status <> :status")
    Double getAverageBasket(@Param("status") String excludedStatus);

    // 🔹 Sales per day (using updatedAt)
    @Query("SELECT new com.example.demo.model.SalesPerDayDTO( " +
           "CAST(o.updatedAt AS date), SUM(o.totalAmount), COUNT(o)) " +
           "FROM Order o " +
           "WHERE o.status <> :status AND o.updatedAt BETWEEN :start AND :end " +
           "GROUP BY CAST(o.updatedAt AS date) " +
           "ORDER BY CAST(o.updatedAt AS date)")
    List<SalesPerDayDTO> getDailySalesBetween(@Param("start") Timestamp start,
                                              @Param("end") Timestamp end,
                                              @Param("status") String excludedStatus);

    // 🔹 Orders in a time range (using updatedAt)
    @Query("SELECT o FROM Order o " +
           "WHERE o.updatedAt BETWEEN :start AND :end " +
           "AND o.status <> :status")
    List<Order> findByUpdatedAtBetweenAndStatusNot(@Param("start") Timestamp start,
                                                   @Param("end") Timestamp end,
                                                   @Param("status") String status);

    // Dans votre OrderRepository.java
@Query("SELECT new com.example.demo.model.SalesPerDayDTO( " +
       "CAST(o.createdAt AS date), SUM(o.totalAmount), COUNT(o)) " +
       "FROM Order o " +
       "WHERE o.status <> :status AND o.updatedAt BETWEEN :start AND :end " +
       "GROUP BY CAST(o.createdAt AS date) " +
       "ORDER BY CAST(o.createdAt AS date)")
List<SalesPerDayDTO> getSalesPerDayBetween(@Param("start") LocalDateTime start,
                                           @Param("end") LocalDateTime end,
                                           @Param("status") String excludedStatus);
}
