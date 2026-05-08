package com.shop.service;

import com.shop.dto.request.CartItemRequest;
import com.shop.dto.response.CartResponse;

public interface CartService {
    CartResponse getCart(String email);
    CartResponse addItem(String email, CartItemRequest request);
    CartResponse updateItem(String email, Long itemId, Integer quantity);
    CartResponse removeItem(String email, Long itemId);
    void clearCart(String email);
}
