package com.serdo.product_api.event;

public record OrderCreatedEvent(Long orderId, double totalPrice) {
}
