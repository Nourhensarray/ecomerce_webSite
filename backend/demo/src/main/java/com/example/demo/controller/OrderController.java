package com.example.demo.controller;

import com.example.demo.dto.CartItemDto;
import com.example.demo.dto.ConfirmOrderRequest;
import com.example.demo.model.CartService;
import com.example.demo.model.Order;
import com.example.demo.model.product;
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

    // 1. Création du PaymentIntent
    @PostMapping("/create-payment-intent")
    public ResponseEntity<?> createPaymentIntent(@RequestBody Map<String, Object> data) {
        Stripe.apiKey = stripeApiKey;

        // Récupération et validation de l'orderId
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

        // Calcul du montant en centimes et application d'un minimum de 50 centimes
        // (€0.50)
        long amount = Math.round(order.getTotalAmount() * 100); // montant en centimes
        amount = Math.max(amount, 50); // Stripe exige au moins 50 centimes EUR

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
                    amount < Math.round(order.getTotalAmount() * 100) ? "Montant ajusté au minimum Stripe de 0,50 €"
                            : ""); // optionnel, pour info front

            return ResponseEntity.ok(responseData);

        } catch (StripeException e) {
            e.printStackTrace(); // trace serveur pour debug
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur création PaymentIntent : " + e.getMessage()));
        }
    }

    @PostMapping("/confirm")
    public ResponseEntity<String> confirmOrder(@RequestBody ConfirmOrderRequest request) {
        Stripe.apiKey = stripeApiKey;

        Optional<Order> orderOpt = orderRepository.findById(request.getOrderId());
        if (orderOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Commande non trouvée");
        }

        Order order = orderOpt.get();
        List<CartItemDto> cartItems = request.getCartItems();

        // Vérification stock
        for (CartItemDto item : cartItems) {
            Optional<product> productOpt = productRepository.findById(item.getProductId());
            if (productOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("Produit introuvable");
            }

            product product = productOpt.get();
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

            // Mise à jour stock
            for (CartItemDto item : cartItems) {
                product product = productRepository.findById(item.getProductId()).get();
                product.setQtedispo(product.getQtedispo() - item.getQuantity());
                productRepository.save(product);
            }

            // Vider le panier utilisateur
            cartService.clearCart(order.getUser().getid());

            // Statut commande
            order.setStatus("confirmée");
            orderRepository.save(order);

            return ResponseEntity.ok("Commande confirmée et paiement réussi");

        } catch (StripeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur Stripe lors de la confirmation : " + e.getMessage());
        }
    }

    /*
     * ---------------------- ADMIN : Gestion des commandes ----------------------
     */

    // Liste des commandes (hors "pending")
    @GetMapping("/admin")
    public List<Order> getAllOrdersAdmin() {
        return orderService.getAllExceptPending();
    }

    @GetMapping
    public List<Order> getAllNonPendingOrders() {
        return orderService.getAllExceptPending();
    }

    // Marquer comme livrée
    @PutMapping("/{id}/deliver")
    public void markAsDelivered(@PathVariable Long id) {
        orderService.markAsDelivered(id);
    }

    // Marquer comme retournée
    @PutMapping("/{id}/return")
    public void markAsReturned(@PathVariable Long id) {
        orderService.markAsReturned(id);
    }

    // Supprimer anciennes commandes livrées
    @DeleteMapping("/clean-old")
    public ResponseEntity<String> deleteOldDelivered() {
        orderService.deleteOldDeliveredOrders();
        return ResponseEntity.ok("Anciennes commandes livrées supprimées");
    }

    // Statistiques globales
    @GetMapping("/overview")
    public ResponseEntity<Map<String, Object>> getOverviewStats(
            @RequestParam("start") String startDate,
            @RequestParam("end") String endDate) {

        Map<String, Object> stats = orderService.getOverviewStats(startDate, endDate);
        return ResponseEntity.ok(stats);
    }

    // Ventes par jour
    @GetMapping("/sales-per-day")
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
