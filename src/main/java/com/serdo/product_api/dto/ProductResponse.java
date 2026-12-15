package com.serdo.product_api.dto;

import com.serdo.product_api.model.Product;

public record ProductResponse(Long id, String name, double price, int stock, String categoryName) {

    public static ProductResponse from(Product p) {
        String categoryName = (p.getCategory() != null) ? p.getCategory().getName() : null;
        return new ProductResponse(p.getId(), p.getName(), p.getPrice(), p.getStock(), categoryName);
    }

}
