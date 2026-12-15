package com.serdo.product_api.controller;

import com.serdo.product_api.dto.OrderRequest;
import com.serdo.product_api.dto.OrderResponse;
import com.serdo.product_api.service.OrderService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Siparisler", description = "Siparis islemleri")
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/orders")
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody OrderRequest request, Authentication auth) {
        OrderResponse saved = orderService.create(request, auth.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/orders/{id}")
    public OrderResponse getById(@PathVariable Long id, Authentication auth) {
        return orderService.getById(id, auth.getName(), isAdmin(auth));
    }

    @GetMapping("/orders")
    public List<OrderResponse> getAll(Authentication auth) {
        return orderService.getAll(auth.getName(), isAdmin(auth));
    }

    @DeleteMapping("/orders/{id}")
    public ResponseEntity<Void> cancel(@PathVariable Long id, Authentication auth) {
        orderService.cancel(id, auth.getName(), isAdmin(auth));
        return ResponseEntity.noContent().build();
    }

    private boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
