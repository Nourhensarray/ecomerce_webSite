package com.example.demo.dto;

import java.util.List;

public class ConfirmOrderRequest {
    private Long orderId;
    private String email;
    private List<CartItemDto> cartItems;
    private String stripePaymentIntentId; // <-- ajouté

    public Long getOrderId() {
        return orderId;
    }

    public String getEmail() {
        return email;
    }

    public List<CartItemDto> getCartItems() {
        return cartItems;
    }

    public String getStripePaymentIntentId() {
        return stripePaymentIntentId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setCartItems(List<CartItemDto> cartItems) {
        this.cartItems = cartItems;
    }

    public void setStripePaymentIntentId(String stripePaymentIntentId) {
        this.stripePaymentIntentId = stripePaymentIntentId;
    }
}
