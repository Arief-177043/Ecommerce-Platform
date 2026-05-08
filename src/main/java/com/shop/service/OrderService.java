package com.shop.service;

import com.shop.dto.request.OrderRequest;
import com.shop.dto.response.OrderResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {
    OrderResponse placeOrder(String email, OrderRequest request);
    OrderResponse getOrder(String email, Long orderId);
    Page<OrderResponse> getUserOrders(String email, Pageable pageable);
    Page<OrderResponse> getAllOrders(Pageable pageable);
    OrderResponse updateOrderStatus(Long orderId, String status);
}
