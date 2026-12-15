package com.serdo.product_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record ProductRequest(
        @NotBlank(message = "Urun adi bos olamaz. ") String name,
        @Positive(message = "Fiyat 0'dan buyuk olmali. ") double price,
        @PositiveOrZero(message = "Stok negatif olamaz. ") int stock,
        @NotNull(message = "Kategori secilmeli. ") Long categoryId){}
