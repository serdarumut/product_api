package com.serdo.product_api.exception;

import com.serdo.product_api.model.Category;

public class CategoryNotFoundException extends RuntimeException{

        public CategoryNotFoundException(Long id){
            super("Kategori Bulunamadi: " + id);
        }
}
