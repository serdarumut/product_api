package com.serdo.product_api.controller;

import com.serdo.product_api.dto.ProductRequest;
import com.serdo.product_api.dto.ProductResponse;
import com.serdo.product_api.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Ürünler", description = "Ürün işlemleri")
public class ProductController {

    private final ProductService productService;

    @GetMapping("/products")
    public List<ProductResponse> getProducts() {
        return productService.getProducts();
    }

    @GetMapping("/products/{id}")
    public ProductResponse getProduct(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    @GetMapping("/products/search")
    public List<ProductResponse> search(@RequestParam String name) {
        return productService.searchByName(name);
    }

    @PostMapping("/products")
    @Operation(summary = "Yeni ürün ekler")
    @ApiResponse(responseCode = "201", description = "Ürün oluşturuldu")
    @ApiResponse(responseCode = "400", description = "Geçersiz veri")
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        ProductResponse saved = productService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }


    @DeleteMapping("/products/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/products/{id}")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return productService.update(id, request);
    }

    @GetMapping("/products/page")
    public PagedModel<ProductResponse> getProductsPage(Pageable pageable) {
        return new PagedModel<>(productService.getProductsPage(pageable));
    }

    @PostMapping("/products/bulk")
    public ResponseEntity<List<ProductResponse>> createAll(@RequestBody List<@Valid ProductRequest> requests) {
        List<ProductResponse> saved = productService.createAll(requests);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

}



