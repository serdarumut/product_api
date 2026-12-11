package com.serdo.product_api.exception;

public class InsufficientStockException extends RuntimeException{
    public InsufficientStockException(String productName, int stock){
        super("Yetersiz stok: " + productName + " (mevcut: " + stock + ")");
    }
}
