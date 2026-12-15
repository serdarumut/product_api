package com.serdo.product_api.exception;

public class UsernameAlreadyExistsException extends RuntimeException {
    public UsernameAlreadyExistsException(String username) {
        super("Bu kullanici adi zaten alinmis: " + username);
    }
}
