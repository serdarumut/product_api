package com.serdo.product_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Kullanici adi bos olamaz") String username,
        @NotBlank @Size(min = 8, message = "Sifre en az 8 karakter olmali") String password) {
}
