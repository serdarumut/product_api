package com.serdo.product_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Kullanici adi bos olamaz") @Size(max = 50, message = "Kullanici adi en fazla 50 karakter olabilir") String username,
        @NotBlank @Size(min = 8, max = 72, message = "Sifre 8 ile 72 karakter arasinda olmali") String password) {
}
