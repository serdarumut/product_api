package com.serdo.product_api.exception;

public class OrderNotFoundException extends RuntimeException{
    public OrderNotFoundException(Long id) {super("Siparis Bulunamadi: "+ id);}
}
