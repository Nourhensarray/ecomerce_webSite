package com.example.demo.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.sql.Timestamp;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.Product;
import com.example.demo.model.SalesPerDayDTO;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    private static final String STATUS_PENDING = "en attente";
    private static final String STATUS_CONFIRMED = "confirmée";
    private static final String STATUS_DELIVERED = "livrée";
    private static final String STATUS_RETURNED = "en retour";

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    // Voir toutes les commandes sauf "en attente"
    public List<Order> getAllExceptPending() {
        return orderRepository.findAllExceptStatus(STATUS_PENDING);
    }

    @Transactional
    public void markAsDelivered(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!STATUS_CONFIRMED.equals(order.getStatus())) {
            throw new RuntimeException("Order cannot be marked as delivered unless it is confirmed");
        }

        order.setStatus(STATUS_DELIVERED);
        order.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

        // Parcours des orderItems pour mettre à jour le stock
        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            if (product == null) {
                throw new RuntimeException("Product not found for order item: " + item.getId());
            }

            int newStock = product.getQtedispo() - item.getQuantity();
            if (newStock < 0) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName());
            }

            product.setQtedispo(newStock);
            productRepository.save(product);
        }

        orderRepository.save(order);
    }

    @Transactional
    public void markAsReturned(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (STATUS_DELIVERED.equals(order.getStatus())) {
            order.setStatus(STATUS_RETURNED);
            order.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

            // Bulk update stock
            for (OrderItem orderItem : order.getOrderItems()) {
                productRepository.updateStock(orderItem.getProduct().getId(), orderItem.getQuantity());
            }

            orderRepository.save(order);
        }
    }

    // Supprimer les commandes livrées depuis plus d’une semaine
    public void deleteOldDeliveredOrders() {
        Timestamp oneWeekAgo = Timestamp.from(Instant.now().minus(7, ChronoUnit.DAYS));
        List<Order> oldDelivered = orderRepository.findByStatusAndUpdatedAtBefore(STATUS_DELIVERED, oneWeekAgo);
        orderRepository.deleteAll(oldDelivered);
    }

    // Statistiques globales
    public Map<String, Object> getOverviewStats(String startDate, String endDate) {
        Map<String, Object> stats = new HashMap<>();

        try {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);

            Timestamp startTimestamp = Timestamp.valueOf(start.atStartOfDay());
            Timestamp endTimestamp = Timestamp.valueOf(end.plusDays(1).atStartOfDay());

            List<Order> ordersInPeriod = orderRepository.findByUpdatedAtBetweenAndStatusNot(
                    startTimestamp, endTimestamp, STATUS_PENDING);

            if (ordersInPeriod.isEmpty()) {
                stats.put("totalVentes", 0.0);
                stats.put("nombreCommandes", 0);
                stats.put("clientsUniques", 0);
                stats.put("panierMoyen", 0.0);
            } else {
                double totalVentes = ordersInPeriod.stream()
                        .mapToDouble(Order::getTotalAmount)
                        .sum();

                int nombreCommandes = ordersInPeriod.size();

                long clientsUniques = ordersInPeriod.stream()
                        .map(o -> (long) o.getUser().getid()) // ✅ corrected: use relation
                        .distinct()
                        .count();

                double panierMoyen = totalVentes / nombreCommandes;

                stats.put("totalVentes", totalVentes);
                stats.put("nombreCommandes", nombreCommandes);
                stats.put("clientsUniques", (int) clientsUniques);
                stats.put("panierMoyen", panierMoyen);
            }

            return stats;

        } catch (Exception e) {
            e.printStackTrace();
            stats.put("totalVentes", 0.0);
            stats.put("nombreCommandes", 0);
            stats.put("clientsUniques", 0);
            stats.put("panierMoyen", 0.0);
            return stats;
        }
    }

    // Ventes par jour
    // Dans votre OrderService.java
    public List<SalesPerDayDTO> getSalesPerDayBetween(String startDate, String endDate) {
        try {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);

            // Utilisez LocalDateTime au lieu de Timestamp
            LocalDateTime startDateTime = start.atStartOfDay();
            LocalDateTime endDateTime = end.plusDays(1).atStartOfDay();

            System.out.println("=== DEBUG SALES PER DAY ===");
            System.out.println("Start LocalDateTime: " + startDateTime);
            System.out.println("End LocalDateTime: " + endDateTime);
            System.out.println("Excluded status: " + STATUS_PENDING);

            List<SalesPerDayDTO> result = orderRepository.getSalesPerDayBetween(startDateTime, endDateTime,
                    STATUS_PENDING);

            System.out.println("Query result size: " + result.size());
            for (SalesPerDayDTO dto : result) {
                System.out.println("DTO: " + dto.toString());
            }

            return result;

        } catch (Exception e) {
            System.err.println("Error in getSalesPerDayBetween: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }

    public void updateStatus(Long id, String newStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Commande introuvable"));

        String currentStatus = order.getStatus();

        if ("confirmée".equals(currentStatus) && "livrée".equals(newStatus)) {
            order.setStatus("livrée");
        } else if ("livrée".equals(currentStatus) && "en retour".equals(newStatus)) {
            order.setStatus("en retour");
        } else {
            throw new RuntimeException("Transition non autorisée : " + currentStatus + " → " + newStatus);
        }

        order.setUpdatedAt(Timestamp.from(Instant.now()));
        orderRepository.save(order);
    }

}
