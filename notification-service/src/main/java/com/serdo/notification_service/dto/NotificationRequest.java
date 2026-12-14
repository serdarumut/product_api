package com.serdo.notification_service.dto;

import jakarta.validation.constraints.NotNull;

public record NotificationRequest(
        @NotNull Long orderId,
        double totalPrice) {
}
