package com.serdo.product_api.startup;

import com.serdo.product_api.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class StartupRunner implements CommandLineRunner {
    private final ProductService productService;

    public StartupRunner(ProductService productService) {
        this.productService = productService;
    }

    @Override
    public void run(String... args) {
        log.info("Uygulama hazır. Ürün sayısı: {}", productService.getProducts().size());
    }
}
