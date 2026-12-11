package com.serdo.product_api.dto;

import com.serdo.product_api.model.OrderItem;

public record OrderItemResponse(String productName, int quantity, double unitPrice, double lineTotal) {
    public static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(
                item.getProduct().getName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getUnitPrice() * item.getQuantity());
    }
}
