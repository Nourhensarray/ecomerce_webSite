package com.example.demo.controller;

import com.example.demo.dto.CartItemDto;
import com.example.demo.dto.ConfirmOrderRequest;
import com.example.demo.model.CartService;
import com.example.demo.model.Order;
import com.example.demo.model.Product;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.service.OrderService;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Fusion des fonctionnalités de gestion des commandes :
 * - Paiement & confirmation Stripe (côté client)
 * - Gestion et statistiques des commandes (côté admin)
 */

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:3000")
public class OrderController {

    @Autowired
    private CartService cartService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderService orderService;

    @Value("${stripe.apiKey}")
    private String stripeApiKey;

    /* ---------------------- CLIENT : Paiement / Stripe ---------------------- */

    @PostMapping("/create-payment-intent")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> createPaymentIntent(@RequestBody Map<String, Object> data, Authentication auth) {
        Stripe.apiKey = stripeApiKey;

        Object orderIdObj = data.get("orderId");
        if (orderIdObj == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "orderId manquant"));
        }

        long orderId;
        try {
            orderId = Long.parseLong(orderIdObj.toString());
        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "orderId invalide"));
        }

        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Commande non trouvée"));
        }

        Order order = orderOpt.get();

        long amount = Math.round(order.getTotalAmount() * 100);
        amount = Math.max(amount, 50); // Stripe exige au moins 0,50 €

        try {
            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                    .setAmount(amount)
                    .setCurrency("eur")
                    .addPaymentMethodType("card")
                    .setDescription("Paiement commande ID " + order.getId())
                    .build();

            PaymentIntent paymentIntent = PaymentIntent.create(params);

            Map<String, String> responseData = new HashMap<>();
            responseData.put("clientSecret", paymentIntent.getClientSecret());
            responseData.put("note",
                    amount < Math.round(order.getTotalAmount() * 100)
                            ? "Montant ajusté au minimum Stripe de 0,50 €"
                            : "");

            return ResponseEntity.ok(responseData);

        } catch (StripeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur création PaymentIntent : " + e.getMessage()));
        }
    }

    @PostMapping("/confirm")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<String> confirmOrder(@RequestBody ConfirmOrderRequest request, Authentication auth) {
        Stripe.apiKey = stripeApiKey;

        Optional<Order> orderOpt = orderRepository.findById(request.getOrderId());
        if (orderOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Commande non trouvée");
        }

        Order order = orderOpt.get();
        List<CartItemDto> cartItems = request.getCartItems();

        // Vérification stock
        for (CartItemDto item : cartItems) {
            Optional<Product> productOpt = productRepository.findById(item.getProductId());
            if (productOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("Produit introuvable");
            }

            Product product = productOpt.get();
            if (product.getQtedispo() < item.getQuantity()) {
                return ResponseEntity.badRequest().body("Stock insuffisant pour: " + product.getName());
            }
        }

        try {
            PaymentIntent paymentIntent = PaymentIntent.retrieve(request.getStripePaymentIntentId());
            if (!"succeeded".equals(paymentIntent.getStatus())) {
                return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED)
                        .body("Paiement non réussi, status: " + paymentIntent.getStatus());
            }

            for (CartItemDto item : cartItems) {
                Product product = productRepository.findById(item.getProductId()).get();
                product.setQtedispo(product.getQtedispo() - item.getQuantity());
                productRepository.save(product);
            }

            cartService.clearCart(order.getUser().getid());

            order.setStatus("confirmée");
            orderRepository.save(order);

            return ResponseEntity.ok("Commande confirmée et paiement réussi");

        } catch (StripeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur Stripe lors de la confirmation : " + e.getMessage());
        }
    }

    /* ---------------------- ADMIN : Gestion des commandes ---------------------- */

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Order> getAllOrdersAdmin() {
        return orderService.getAllExceptPending();
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<Order> getAllNonPendingOrders(Authentication auth) {
        return orderService.getAllExceptPending();
    }

    // ✅ Unique endpoint for updating status
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long id,
                                               @RequestBody Map<String, String> body) {
        try {
            String newStatus = body.get("status");
            orderService.updateStatus(id, newStatus);
            return ResponseEntity.ok(Map.of("message", "Statut mis à jour avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}/deliver")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> markAsDelivered(@PathVariable Long id) {
        try {
            orderService.markAsDelivered(id);
            return ResponseEntity.ok(Map.of("message", "Commande marquée comme livrée"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}/return")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> markAsReturned(@PathVariable Long id) {
        try {
            orderService.markAsReturned(id);
            return ResponseEntity.ok(Map.of("message", "Commande marquée comme retournée"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/clean-old")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteOldDelivered() {
        orderService.deleteOldDeliveredOrders();
        return ResponseEntity.ok("Anciennes commandes livrées supprimées");
    }

    @GetMapping("/overview")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getOverviewStats(
            @RequestParam("start") String startDate,
            @RequestParam("end") String endDate) {
        Map<String, Object> stats = orderService.getOverviewStats(startDate, endDate);
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/sales-per-day")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getSalesPerDay(
            @RequestParam("start") String startDate,
            @RequestParam("end") String endDate) {
        try {
            Object salesData = orderService.getSalesPerDayBetween(startDate, endDate);
            return ResponseEntity.ok(salesData);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erreur lors du calcul");
        }
    }
}
