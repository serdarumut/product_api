package com.serdo.product_api.dto;

import com.serdo.product_api.model.Order;

import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(Long id, String username, LocalDateTime createdAt, double totalPrice, List<OrderItemResponse> items) {
    public static OrderResponse from(Order order) {
        String username = (order.getUser() != null) ? order.getUser().getUsername() : null;
        return new OrderResponse(
                order.getId(),
                username,
                order.getCreatedAt(),
                order.getTotalPrice(),
                order.getItems().stream().map(OrderItemResponse::from).toList());
    }
}
