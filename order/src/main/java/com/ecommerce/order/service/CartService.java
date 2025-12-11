package com.ecommerce.order.service;

import com.ecommerce.order.dto.CartItemRequest;
import com.ecommerce.order.dto.CartItemResponse;

import java.util.List;

public interface CartService {
    void addToCart(String userId, CartItemRequest cartItemRequest);

    void removeFromCart(String userId, Long productId);

    List<CartItemResponse> getCartItems(String userId);

    void clearCart(String userId);
}
