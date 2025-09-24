package com.example.demo.controller;

import java.util.*;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.model.*;
import com.example.demo.repository.ClientRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.OrderRepository;
import com.example.demo.service.UserService;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "http://localhost:3000")
public class CartController {

    private final CartService cartService;
    private final UserService userService;
    private final ClientRepository clientRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public CartController(CartService cartService,
                          UserService userService,
                          ClientRepository clientRepository,
                          ProductRepository productRepository,
                          OrderRepository orderRepository) {
        this.cartService = cartService;
        this.userService = userService;
        this.clientRepository = clientRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    // ---------- Ajouter un produit au panier ----------
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> saveCartItem(@RequestBody Map<String, Object> cartData,
                                          Authentication auth) {
        try {
            if (auth == null || !auth.isAuthenticated())
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur non authentifié");

            client user = (client) auth.getPrincipal();
            if (user == null)
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur introuvable");

            Integer userId = user.getid();

            Long productId = cartData.get("productId") != null ? Long.valueOf(cartData.get("productId").toString()) : null;
            Integer quantity = cartData.get("quantity") != null ? Integer.valueOf(cartData.get("quantity").toString()) : null;
            String size = cartData.get("size") != null ? cartData.get("size").toString() : null;
            Double unitPrice = cartData.get("unitPrice") != null ? Double.valueOf(cartData.get("unitPrice").toString()) : null;

            if (productId == null || quantity == null || unitPrice == null)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Données du produit manquantes");

            CartItem saved = cartService.addOrUpdate(userId, productId, quantity, size, unitPrice);
            return ResponseEntity.ok(Map.of("message", "Produit ajouté au panier", "cartItem", saved));

        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erreur serveur lors de l'ajout au panier", "error", e.getMessage()));
        }
    }

    // ---------- Obtenir le panier ----------
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getCart(Authentication auth) {
        try {
            if (auth == null || !auth.isAuthenticated())
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur non authentifié");

            client user = (client) auth.getPrincipal();
            if (user == null)
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur introuvable");

            List<CartItem> items = cartService.getCart(user.getid());
            return ResponseEntity.ok(Map.of("cartItems", items));

        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erreur serveur lors de la récupération du panier", "error", e.getMessage()));
        }
    }

    // ---------- Supprimer un produit du panier ----------
    @DeleteMapping("/{productId}/{size}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> deleteCartItem(@PathVariable Long productId,
                                            @PathVariable String size,
                                            Authentication auth) {
        try {
            if (auth == null || !auth.isAuthenticated())
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur non authentifié");

            client user = (client) auth.getPrincipal();
            if (user == null)
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur introuvable");

            cartService.deleteItem(user.getid(), productId, size);
            return ResponseEntity.ok(Map.of("message", "Produit supprimé du panier"));

        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erreur serveur lors de la suppression du panier", "error", e.getMessage()));
        }
    }

    // ---------- Validation du panier ----------
    @PostMapping("/validate-cart")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> validateCart(Authentication auth) {
        try {
            if (auth == null || !auth.isAuthenticated())
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur non authentifié");

            client user = (client) auth.getPrincipal();
            if (user == null)
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur introuvable");

            Integer userId = user.getid();
            List<CartItem> cartItems = cartService.getCart(userId);

            if (cartItems.isEmpty())
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("message", "Panier vide"));

            List<OrderItem> orderItems = new ArrayList<>();
            double total = 0.0;

            for (CartItem cartItem : cartItems) {
                Product product = productRepository.findById(cartItem.getProductId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.BAD_REQUEST, "Produit introuvable id=" + cartItem.getProductId()));

                if (cartItem.getSize() == null || cartItem.getSize().isBlank())
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(Map.of("message", "Taille non définie pour " + product.getName()));

                if (product.getQtedispo() < cartItem.getQuantity())
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(Map.of("message", "Stock insuffisant pour " + product.getName()));

                OrderItem oi = new OrderItem();
                oi.setProduct(product);
                oi.setQuantity(cartItem.getQuantity());
                oi.setUnitPrice(cartItem.getUnitPrice());
                orderItems.add(oi);

                total += cartItem.getQuantity() * cartItem.getUnitPrice();
            }

            Order order = new Order();
            order.setUser(user);
            order.setTotalAmount(total);
            order.setOrderItems(orderItems);
            order.setBillingAddress(user.getAddress());
            order.setShippingAddress(user.getAddress());
            orderItems.forEach(oi -> oi.setOrder(order));

            // Mise à jour du stock
            for (CartItem ci : cartItems) {
                productRepository.findById(ci.getProductId()).ifPresent(p -> {
                    p.setQtedispo(p.getQtedispo() - ci.getQuantity());
                    productRepository.save(p);
                });
            }

            orderRepository.save(order);
            cartService.clearCart(userId);

            return ResponseEntity.ok(Map.of("message", "Panier validé", "orderId", order.getId()));

        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erreur serveur lors de la validation du panier", "error", e.getMessage()));
        }
    }
}
