package com.example.demo.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;

import com.example.demo.dto.CartItemDto;
import com.example.demo.model.CartItem;
import com.example.demo.model.CartService;
import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.client;
import com.example.demo.model.product;
import com.example.demo.repository.ClientRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.OrderRepository;
import com.example.demo.service.UserService;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class CartController {

    private final CartService cartService;
    private final UserService userService;
    private final ClientRepository clientRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    // Ajouter un produit au panier
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> saveCartItem(@RequestBody CartItemDto dto,
            Authentication auth) {
        String email = auth.getName();
        Integer userId = userService.findUserIdByEmail(email);
        CartItem saved = cartService.addOrUpdate(userId, dto);
        return ResponseEntity.ok(saved);
    }

    // Obtenir le panier de l'utilisateur connecté
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<CartItem>> getCart(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Integer userId = userService.findUserIdByEmail(auth.getName());
        return ResponseEntity.ok(cartService.getCart(userId));
    }

    // Supprimer un produit du panier
    @DeleteMapping("/{productId}/{size}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> deleteCartItem(@PathVariable Long productId,
            @PathVariable String size,
            Authentication auth) {
        Integer userId = userService.findUserIdByEmail(auth.getName());
        cartService.deleteItem(userId, productId, size);
        return ResponseEntity.ok().build();
    }

    // Valider les items du panier
    @PostMapping("/validate-cart")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> validateCart(Authentication authentication) {

        // 1. Vérification authentification
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String email = authentication.getName();
        Integer userId = userService.findUserIdByEmail(email);

        // 2. Récupérer panier réel
        List<CartItem> realCartItems = cartService.getCart(userId);
        if (realCartItems.isEmpty()) {
            return ResponseEntity.badRequest().body("Votre panier est vide.");
        }

        // 3. Vérifier existence utilisateur
        Optional<client> userOpt = clientRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Utilisateur introuvable.");
        }
        client user = userOpt.get();

        // 4. Validation stock + création order + calcul total
        double total = 0.0;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : realCartItems) {
            Optional<product> productOpt = productRepository.findById(cartItem.getProductId());
            if (productOpt.isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("error", "Produit introuvable (id=" + cartItem.getProductId() + ")"));
            }
            product product = productOpt.get();

            if (product.getQtedispo() < cartItem.getQuantity()) {
                return ResponseEntity.badRequest().body(
                        Map.of("error", "Stock insuffisant pour " + product.getName()));
            }
            if (cartItem.getSize() == null || cartItem.getSize().isBlank()) {
                return ResponseEntity.badRequest().body(
                        Map.of("error", "La taille doit être définie"));
            }

            OrderItem oi = new OrderItem();
            oi.setProduct(product);
            oi.setQuantity(cartItem.getQuantity());
            oi.setUnitPrice(cartItem.getUnitPrice()); // Utiliser le prix dans le panier (stocké)

            orderItems.add(oi);
            total += cartItem.getUnitPrice() * cartItem.getQuantity();
        }

        Order order = new Order();
        order.setUser(user);
        order.setTotalAmount(total);
        order.setOrderItems(orderItems);
        order.setBillingAddress(user.getAddress());
        order.setShippingAddress(user.getAddress());

        orderItems.forEach(oi -> oi.setOrder(order));

        orderRepository.save(order); // Sauvegarde la commande et les items

        // 5. Retourner la confirmation
        return ResponseEntity.ok(Map.of(
                "message", "Panier validé !",
                "orderId", order.getId()));
    }
}
