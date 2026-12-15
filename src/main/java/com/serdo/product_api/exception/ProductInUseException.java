package com.serdo.product_api.exception;

public class ProductInUseException extends RuntimeException {
    public ProductInUseException(Long id) {
        super("Urun siparislerde kullaniliyor, silinemez: " + id);
    }
}
