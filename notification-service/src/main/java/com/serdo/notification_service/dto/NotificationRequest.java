package com.serdo.notification_service.dto;

public record NotificationRequest(Long orderId, double totalPrice) {
}
