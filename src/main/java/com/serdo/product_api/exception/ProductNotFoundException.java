package com.serdo.product_api.exception;


public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(Long id) {
        super("Ürün bulunamadı: " + id);
    }

}
