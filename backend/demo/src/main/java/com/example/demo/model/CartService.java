// src/main/java/com/example/demo/service/CartService.java
package com.example.demo.model;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import com.example.demo.dto.CartItemDto;
import com.example.demo.repository.CartRepository;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepo;

    /** Ajout ou incrément de quantité pour un user donné */
    @Transactional
    public CartItem addOrUpdate(Integer userId, CartItemDto dto) {

        Long productId = dto.getProductId(); // plus de .intValue()

        CartItem item = cartRepo
                .findByUserIdAndProductIdAndSize(userId, productId, dto.getSize())
                .orElseGet(() -> {
                    CartItem ci = new CartItem();
                    ci.setUserId(userId);
                    ci.setProductId(productId);
                    ci.setSize(dto.getSize());
                    ci.setQuantity(0);
                    ci.setUnitPrice(dto.getunitPrice());
                    return ci;
                });

        item.setQuantity(item.getQuantity() + dto.getQuantity());
        return cartRepo.save(item);
    }

    @Transactional
    public void deleteItem(Integer userId, Long productId, String size) {
        System.out.println("Deleting cart item: userId=" + userId + ", productId=" + productId + ", size=" + size);
        cartRepo.deleteByUserIdAndProductIdAndSize(userId, productId, size);
        System.out.println("Delete executed.");
    }

    @Transactional(readOnly = true)
    public List<CartItem> getCart(int userId) {
        return cartRepo.findByUserId(userId);
    }

    @Transactional
    public void clearCart(int userId) {
        cartRepo.deleteByUserId(userId);
    }

}