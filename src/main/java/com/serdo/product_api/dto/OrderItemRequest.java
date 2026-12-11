package com.serdo.product_api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderItemRequest(
        @NotNull(message = "Urun Secilmeli. ") Long productId,
        @Positive(message = "Adet 0'dan buyuk olmali") int quantity)
{
}
