package com.serdo.product_api.dto;

import com.serdo.product_api.model.Order;

import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(Long id, LocalDateTime createdAt, double totalPrice, List<OrderItemResponse> items) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCreatedAt(),
                order.getTotalPrice(),
                order.getItems().stream().map(OrderItemResponse::from).toList());
    }
}
