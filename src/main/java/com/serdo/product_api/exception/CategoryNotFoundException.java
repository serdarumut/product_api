package com.serdo.product_api.exception;


public class CategoryNotFoundException extends RuntimeException{

        public CategoryNotFoundException(Long id){
            super("Kategori Bulunamadi: " + id);
        }
}
