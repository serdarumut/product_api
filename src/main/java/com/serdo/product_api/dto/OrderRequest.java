package com.serdo.product_api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record OrderRequest(
        @NotEmpty(message = "Siparis en az bir urun icermelidir.")
        List<@Valid OrderItemRequest> items) {
}
