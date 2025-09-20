package com.example.demo.model;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Removed lombok import - using manual constructor instead

// Removed CartItemDto import
import com.example.demo.repository.CartRepository;

@Service
public class CartService {

    private final CartRepository cartRepo;

    // Manual constructor to replace @RequiredArgsConstructor
    public CartService(CartRepository cartRepo) {
        this.cartRepo = cartRepo;
    }

    /** Ajout ou incrément de quantité pour un user donné */
    @Transactional
    public CartItem addOrUpdate(Integer userId, Long productId, Integer quantity, String size, Double unitPrice) {
        // Validation des paramètres d'entrée
        if (userId == null || productId == null) {
            throw new IllegalArgumentException("Les paramètres userId et productId ne peuvent pas être null");
        }
        
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive");
        }

        if (unitPrice == null || unitPrice <= 0) {
            throw new IllegalArgumentException("Le prix unitaire doit être positif");
        }

        CartItem item = cartRepo
                .findByUserIdAndProductIdAndSize(userId, productId, size)
                .orElseGet(() -> {
                    CartItem ci = new CartItem();
                    ci.setUserId(userId);
                    ci.setProductId(productId);
                    ci.setSize(size);
                    ci.setQuantity(0);
                    ci.setUnitPrice(unitPrice);
                    return ci;
                });

        item.setQuantity(item.getQuantity() + quantity);
        
        // Mettre à jour le prix si nécessaire (au cas où le prix aurait changé)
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
        
        System.out.println("Deleting cart item: userId=" + userId + ", productId=" + productId + ", size=" + size);
        int deletedCount = cartRepo.deleteByUserIdAndProductIdAndSize(userId, productId, size);
        System.out.println("Delete executed. Items deleted: " + deletedCount);
        
        if (deletedCount == 0) {
            System.out.println("Warning: No cart items were deleted for the given criteria");
        }
    }

    @Transactional(readOnly = true)
    public List<CartItem> getCart(int userId) {
        return cartRepo.findByUserId(userId);
    }

    @Transactional
    public void clearCart(int userId) {
        int deletedCount = cartRepo.deleteByUserId(userId);
        System.out.println("Cart cleared for user " + userId + ". Items deleted: " + deletedCount);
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