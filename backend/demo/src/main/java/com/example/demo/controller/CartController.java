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

// Removed lombok import - using manual constructor instead

// Removed CartItemDto import
import com.example.demo.model.CartItem;
import com.example.demo.model.CartService;
import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.client;
import com.example.demo.model.Product;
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

    // Manual constructor to replace @RequiredArgsConstructor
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

    // Ajouter un produit au panier
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> saveCartItem(@RequestBody Map<String, Object> cartData,
            Authentication auth) {
        try {
            String email = auth.getName();
            Integer userId = userService.findUserIdByEmail(email);

            // Extract data from Map
            Long productId = Long.valueOf(cartData.get("productId").toString());
            Integer quantity = Integer.valueOf(cartData.get("quantity").toString());
            String size = cartData.get("size") != null ? cartData.get("size").toString() : null;
            Double unitPrice = Double.valueOf(cartData.get("unitPrice").toString());

            CartItem saved = cartService.addOrUpdate(userId, productId, quantity, size, unitPrice);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur lors de l'ajout au panier: " + e.getMessage());
        }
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
        System.out.println("=== Contenu du panier ===");
        realCartItems.forEach(item -> {
            System.out.println("productId: " + item.getProductId() +
                    ", quantity: " + item.getQuantity() +
                    ", size: " + item.getSize() +
                    ", unitPrice: " + item.getUnitPrice());
        });
        System.out.println("========================");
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
            Optional<Product> productOpt = productRepository.findById(cartItem.getProductId());
            if (productOpt.isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("error", "Produit introuvable (id=" + cartItem.getProductId() + ")"));
            }
            Product product = productOpt.get();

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

        // Mettre à jour le stock des produits
        for (CartItem cartItem : realCartItems) {
            Optional<Product> productOpt = productRepository.findById(cartItem.getProductId());
            if (productOpt.isPresent()) {
                Product product = productOpt.get();
                product.setQtedispo(product.getQtedispo() - cartItem.getQuantity());
                productRepository.save(product);
            }
        }

        orderRepository.save(order); // Sauvegarde la commande et les items

        // Vider le panier après validation réussie
        cartService.clearCart(userId);

        // 5. Retourner la confirmation
        return ResponseEntity.ok(Map.of(
                "message", "Panier validé !",
                "orderId", order.getId()));
    }
}