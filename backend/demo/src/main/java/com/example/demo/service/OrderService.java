package com.example.demo.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.sql.Timestamp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.product;
import com.example.demo.model.SalesPerDayDTO;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductRepository;

import jakarta.transaction.Transactional;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;
    private final ProductRepository productRepository;

    // Voir toutes les commandes sauf "en attente"
    public List<Order> getAllExceptPending() {
        List<Order> orders = orderRepository.findAllExceptPendingNormalized();
        // for (Order o : orders) {
        // System.out.println("Commande ID: " + o.getId() + " | Status: [" +
        // o.getStatus() + "]");
        // }
        return orders;
    }

    @Transactional
    public void markAsDelivered(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!"confirmée".equals(order.getStatus())) {
            throw new RuntimeException("Order cannot be marked as delivered unless it is confirmed");
        }

        order.setStatus("livrée");
        order.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

        // Parcours des orderItems pour mettre à jour le stock
        for (OrderItem item : order.getOrderItems()) {
            product product = item.getProduct();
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
        Order order = orderRepository.findById(orderId).orElseThrow();
        if ("livrée".equals(order.getStatus())) {
            order.setStatus("en retour");
            order.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

            // Bulk update stock using a custom query
            for (OrderItem orderItem : order.getOrderItems()) {
                productRepository.updateStock(orderItem.getProduct().getId(), orderItem.getQuantity());
            }

            orderRepository.save(order);
        }
    }

    // Supprimer les commandes livrées depuis plus d’une semaine
    public void deleteOldDeliveredOrders() {
        Timestamp oneWeekAgo = Timestamp.from(Instant.now().minus(7, ChronoUnit.DAYS));
        List<Order> oldDelivered = orderRepository.findByStatusAndUpdatedAtBefore("livrée", oneWeekAgo);
        orderRepository.deleteAll(oldDelivered);
    }

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    public Map<String, Object> getOverviewStats(String startDate, String endDate) {
        System.out.println("=== SERVICE OVERVIEW STATS ===");
        System.out.println("Période demandée: " + startDate + " -> " + endDate);

        try {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);

            // Convertir LocalDate en Timestamp pour correspondre à votre modèle
            Timestamp startTimestamp = Timestamp.valueOf(start.atStartOfDay());
            Timestamp endTimestamp = Timestamp.valueOf(end.plusDays(1).atStartOfDay()); // Inclure toute la journée de
                                                                                        // fin

            // Utiliser votre méthode existante qui fonctionne avec Timestamp
            List<Order> ordersInPeriod = orderRepository.findByCreatedAtBetweenAndStatusNot(
                    startTimestamp, endTimestamp);

            System.out.println("Commandes trouvées: " + ordersInPeriod.size());

            Map<String, Object> stats = new HashMap<>();

            if (ordersInPeriod.isEmpty()) {
                stats.put("totalVentes", 0.0);
                stats.put("nombreCommandes", 0);
                stats.put("clientsUniques", 0);
                stats.put("panierMoyen", 0.0);
            } else {
                double totalVentes = ordersInPeriod.stream()
                        .mapToDouble(Order::getTotalAmount) // ← Utilisez getTotalAmount pas getTotal
                        .sum();

                int nombreCommandes = ordersInPeriod.size();

                long clientsUniques = ordersInPeriod.stream()
                        .map(o -> {
                            Object user = o.getUser();
                            // Replace 'Object' with the actual User type if known, e.g., 'User user =
                            // o.getUser();'
                            // If 'user' is of type 'client', ensure 'client' has a getId() method, or use
                            // the correct method to get the unique identifier.
                            // Example if 'client' has a 'getClientId()' method:
                            // return ((client) user).getClientId();
                            // For now, assuming 'getId()' exists on the returned object:
                            return user != null ? user.toString() : "";
                        })
                        .distinct()
                        .count();

                double panierMoyen = totalVentes / nombreCommandes;

                stats.put("totalVentes", totalVentes);
                stats.put("nombreCommandes", nombreCommandes);
                stats.put("clientsUniques", (int) clientsUniques);
                stats.put("panierMoyen", panierMoyen);
            }

            System.out.println("Stats calculées: " + stats);
            return stats;

        } catch (Exception e) {
            System.err.println("Erreur: " + e.getMessage());
            e.printStackTrace();

            Map<String, Object> emptyStats = new HashMap<>();
            emptyStats.put("totalVentes", 0.0);
            emptyStats.put("nombreCommandes", 0);
            emptyStats.put("clientsUniques", 0);
            emptyStats.put("panierMoyen", 0.0);
            return emptyStats;
        }
    }
    // Dans OrderService.java, AJOUTEZ cette méthode :

    public List<SalesPerDayDTO> getSalesPerDayBetween(String startDate, String endDate) {
        System.out.println("=== SERVICE SALES PER DAY BETWEEN ===");
        System.out.println("Période: " + startDate + " -> " + endDate);

        try {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);

            // Convertir en Timestamp
            Timestamp startTimestamp = Timestamp.valueOf(start.atStartOfDay());
            Timestamp endTimestamp = Timestamp.valueOf(end.plusDays(1).atStartOfDay());

            // Appeler votre repository
            List<SalesPerDayDTO> result = orderRepository.getSalesPerDayBetween(startTimestamp, endTimestamp);

            System.out.println("Sales per day résultats: " + result.size());
            return result;

        } catch (Exception e) {
            System.err.println("Erreur getSalesPerDayBetween: " + e.getMessage());
            e.printStackTrace();
            return List.of(); // Liste vide en cas d'erreur
        }
    }
}