package com.serdo.product_api.service;

import com.serdo.product_api.dto.ProductRequest;
import com.serdo.product_api.dto.ProductResponse;
import com.serdo.product_api.exception.CategoryNotFoundException;
import com.serdo.product_api.exception.ProductInUseException;
import com.serdo.product_api.exception.ProductNotFoundException;
import com.serdo.product_api.model.Category;
import com.serdo.product_api.model.Product;
import com.serdo.product_api.repository.CategoryRepository;
import com.serdo.product_api.repository.OrderRepository;
import com.serdo.product_api.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final OrderRepository orderRepository;

    @Cacheable("products")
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
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse create(ProductRequest request) {
        Category category = findCategory(request.categoryId());
        Product product = new Product(null, request.name(), request.price(), request.stock(), category);
        Product saved = productRepository.save(product);
        return ProductResponse.from(saved);
    }

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public void delete(Long id) {
        findProduct(id);
        if (orderRepository.existsItemWithProduct(id)) {
            throw new ProductInUseException(id);
        }
        productRepository.deleteById(id);
    }

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse update(Long id, ProductRequest request) {
        Product existing = findProduct(id);
        existing.setName(request.name());
        existing.setPrice(request.price());
        existing.setStock(request.stock());
        existing.setCategory(findCategory(request.categoryId()));
        return ProductResponse.from(existing);
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    public Page<ProductResponse> getProductsPage(Pageable pageable) {
        return productRepository.findAll(pageable).map(ProductResponse::from);
    }

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public List<ProductResponse> createAll(List<ProductRequest> requests) {
        List<ProductResponse> result = new ArrayList<>();
        for (ProductRequest request : requests) {
            result.add(create(request));
        }
        return result;
    }
}
