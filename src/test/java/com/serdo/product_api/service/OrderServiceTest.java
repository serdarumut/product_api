package com.serdo.product_api.service;

import com.serdo.product_api.dto.OrderItemRequest;
import com.serdo.product_api.dto.OrderRequest;
import com.serdo.product_api.dto.OrderResponse;
import com.serdo.product_api.event.OrderCreatedEvent;
import com.serdo.product_api.exception.InsufficientStockException;
import com.serdo.product_api.exception.OrderNotFoundException;
import com.serdo.product_api.model.AppUser;
import com.serdo.product_api.model.Order;
import com.serdo.product_api.model.Product;
import com.serdo.product_api.model.Role;
import com.serdo.product_api.repository.OrderRepository;
import com.serdo.product_api.repository.ProductRepository;
import com.serdo.product_api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    OrderRepository orderRepository;

    @Mock
    ProductRepository productRepository;

    @Mock
    UserRepository userRepository;

    @Mock
    ApplicationEventPublisher eventPublisher;

    Clock clock = Clock.fixed(Instant.parse("2026-12-11T10:00:00Z"), ZoneOffset.UTC);

    OrderService orderService;

    AppUser ali;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepository, productRepository, userRepository, clock, eventPublisher);
        ali = new AppUser();
        ali.setUsername("ali");
        ali.setRole(Role.USER);
    }

    @Test
    void create_stokYetersizse_hataFirlatirVeKaydetmez() {
        when(userRepository.findByUsername("ali")).thenReturn(Optional.of(ali));
        Product laptop = new Product(1L, "Laptop", 25000, 2, null);
        when(productRepository.findById(1L)).thenReturn(Optional.of(laptop));

        OrderRequest request = new OrderRequest(List.of(new OrderItemRequest(1L, 5)));

        assertThatThrownBy(() -> orderService.create(request, "ali"))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Laptop");

        verify(orderRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void create_stokYeterliyse_toplamiHesaplarVeStoguDuser() {
        when(userRepository.findByUsername("ali")).thenReturn(Optional.of(ali));
        Product laptop = new Product(1L, "Laptop", 25000, 5, null);
        Product mouse = new Product(2L, "Mouse", 500, 50, null);
        when(productRepository.findById(1L)).thenReturn(Optional.of(laptop));
        when(productRepository.findById(2L)).thenReturn(Optional.of(mouse));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderRequest request = new OrderRequest(List.of(
                new OrderItemRequest(1L, 1),
                new OrderItemRequest(2L, 2)));

        OrderResponse response = orderService.create(request, "ali");

        assertThat(response.totalPrice()).isEqualTo(26000);
        assertThat(response.username()).isEqualTo("ali");
        assertThat(response.items()).hasSize(2);
        assertThat(response.createdAt()).isEqualTo(LocalDateTime.of(2026, 12, 11, 10, 0));
        assertThat(laptop.getStock()).isEqualTo(4);
        assertThat(mouse.getStock()).isEqualTo(48);
        verify(orderRepository).save(any(Order.class));
        verify(eventPublisher).publishEvent(new OrderCreatedEvent(null, 26000.0));
    }

    @Test
    void getById_baskasininSiparisi_bulunamadiFirlatir() {
        AppUser veli = new AppUser();
        veli.setUsername("veli");
        Order order = new Order();
        order.setUser(veli);
        when(orderRepository.findByIdWithItems(5L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.getById(5L, "ali", false))
                .isInstanceOf(OrderNotFoundException.class);
    }

    @Test
    void getById_adminHerSiparisiGorur() {
        AppUser veli = new AppUser();
        veli.setUsername("veli");
        Order order = new Order();
        order.setUser(veli);
        when(orderRepository.findByIdWithItems(5L)).thenReturn(Optional.of(order));

        OrderResponse response = orderService.getById(5L, "admin", true);

        assertThat(response.username()).isEqualTo("veli");
    }
}
