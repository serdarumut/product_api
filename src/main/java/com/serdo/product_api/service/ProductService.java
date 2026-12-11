package com.serdo.product_api.service;

import com.serdo.product_api.dto.OrderResponse;
import com.serdo.product_api.dto.ProductRequest;
import com.serdo.product_api.dto.ProductResponse;
import com.serdo.product_api.exception.CategoryNotFoundException;
import com.serdo.product_api.exception.ProductNotFoundException;
import com.serdo.product_api.model.Category;
import com.serdo.product_api.model.Product;
import com.serdo.product_api.repository.CategoryRepository;
import com.serdo.product_api.repository.ProductRepository;
import jakarta.persistence.Entity;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public List<ProductResponse> getProducts() {
        List<ProductResponse> result = new ArrayList<>();
        for (Product p : productRepository.findAllWithCategory()) {
            result.add(ProductResponse.from(p));
        }
        return result;
    }

    public List<ProductResponse> searchByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name)
                .stream()
                .map(ProductResponse::from)
                .toList();
    }

    public ProductResponse getProductById(Long id) {
        return ProductResponse.from(findProduct(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Category category = findCategory(request.categoryId());
        Product product = new Product(null, request.name(), request.price(), 0, category);
        Product saved = productRepository.save(product);
        return ProductResponse.from(saved);
    }

    @Transactional
    public void delete(Long id) {
        findProduct(id);
        productRepository.deleteById(id);
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product existing = findProduct(id);
        existing.setName(request.name());
        existing.setPrice(request.price());
        existing.setCategory(findCategory(request.categoryId()));
        Product saved = productRepository.save(existing);
        return ProductResponse.from(saved);
    }

    private Product findProduct(Long id) {
        Optional<Product> kutu = productRepository.findById(id);
        if (kutu.isEmpty()) {
            throw new ProductNotFoundException(id);
        }
        return kutu.get();
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    public Page<ProductResponse> getProductsPage(Pageable pageable) {
        return productRepository.findAll(pageable).map(ProductResponse::from);
    }

    @Transactional
    public List<ProductResponse> createAll(List<ProductRequest> requests) {
        List<ProductResponse> result = new ArrayList<>();
        for (ProductRequest request : requests) {
            result.add(create(request));
        }
        return result;
    }




}
