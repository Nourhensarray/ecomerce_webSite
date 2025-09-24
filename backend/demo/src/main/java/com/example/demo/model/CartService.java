package com.example.demo.model;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.repository.CartRepository;

@Service
public class CartService {

    private final CartRepository cartRepo;

    public CartService(CartRepository cartRepo) {
        this.cartRepo = cartRepo;
    }

    /** Ajout ou incrément de quantité pour un user donné */
    @Transactional
    public CartItem addOrUpdate(Integer userId, Long productId, Integer quantity, String size, Double unitPrice) {
        if (userId == null || productId == null) {
            throw new IllegalArgumentException("userId et productId ne peuvent pas être null");
        }

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive");
        }

        if (unitPrice == null || unitPrice <= 0) {
            throw new IllegalArgumentException("Le prix unitaire doit être positif");
        }

        Optional<CartItem> existing = cartRepo.findByUserIdAndProductIdAndSize(userId, productId, size);

        CartItem item = existing.orElseGet(() -> {
            CartItem ci = new CartItem();
            ci.setUserId(userId);
            ci.setProductId(productId);
            ci.setSize(size);
            ci.setQuantity(0);
            ci.setUnitPrice(unitPrice);
            return ci;
        });

        item.setQuantity(item.getQuantity() + quantity);

        // Mise à jour du prix si nécessaire
        if (!item.getUnitPrice().equals(unitPrice)) {
            item.setUnitPrice(unitPrice);
        }

        return cartRepo.save(item);
    }

    @Transactional
    public void deleteItem(Integer userId, Long productId, String size) {
        if (userId == null || productId == null) {
            throw new IllegalArgumentException("userId et productId ne peuvent pas être null");
        }

        try {
            int deletedCount = cartRepo.deleteByUserIdAndProductIdAndSize(userId, productId, size);
            System.out.println("Deleted " + deletedCount + " cart items for userId=" + userId);
        } catch (Exception e) {
            System.err.println("Erreur deleteItem: " + e.getMessage());
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public List<CartItem> getCart(int userId) {
        try {
            return cartRepo.findByUserId(userId);
        } catch (Exception e) {
            System.err.println("Erreur getCart: " + e.getMessage());
            throw e;
        }
    }

    @Transactional
    public void clearCart(int userId) {
        try {
            int deletedCount = cartRepo.deleteByUserId(userId);
            System.out.println("Cart cleared for user " + userId + ". Items deleted: " + deletedCount);
        } catch (Exception e) {
            System.err.println("Erreur clearCart: " + e.getMessage());
            throw e;
        }
    }

    @Transactional
    public void updateQuantity(Integer userId, Long productId, String size, int newQuantity) {
        if (newQuantity <= 0) {
            deleteItem(userId, productId, size);
            return;
        }

        CartItem item = cartRepo.findByUserIdAndProductIdAndSize(userId, productId, size)
                .orElseThrow(() -> new RuntimeException("Item not found in cart"));

        item.setQuantity(newQuantity);
        cartRepo.save(item);
    }
}
