package com.serdo.product_api.service;

import com.serdo.product_api.client.NotificationClient;
import com.serdo.product_api.dto.OrderItemRequest;
import com.serdo.product_api.dto.OrderRequest;
import com.serdo.product_api.dto.OrderResponse;
import com.serdo.product_api.exception.InsufficientStockException;
import com.serdo.product_api.exception.OrderNotFoundException;
import com.serdo.product_api.exception.ProductNotFoundException;
import com.serdo.product_api.model.Order;
import com.serdo.product_api.model.OrderItem;
import com.serdo.product_api.model.Product;
import com.serdo.product_api.repository.OrderRepository;
import com.serdo.product_api.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final Clock clock;
    private final NotificationClient notificationClient;

    @Transactional
    public OrderResponse create(OrderRequest request) {
        Order order = new Order();
        order.setCreatedAt(LocalDateTime.now(clock));

        double total = 0;
        for (OrderItemRequest itemRequest : request.items()) {
            Product product = productRepository.findById(itemRequest.productId())
                    .orElseThrow(() -> new ProductNotFoundException(itemRequest.productId()));
            log.debug("Ürün bulundu: {}", product.getName());

            if (product.getStock() < itemRequest.quantity()) {
                log.warn("Yetersiz stok: {} (mevcut: {}, istenen: {})", product.getName(), product.getStock(), itemRequest.quantity());
                throw new InsufficientStockException(product.getName(), product.getStock());
            }
            product.setStock(product.getStock() - itemRequest.quantity());

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(itemRequest.quantity());
            item.setUnitPrice(product.getPrice());
            order.addItem(item);

            total += product.getPrice() * itemRequest.quantity();
        }
        order.setTotalPrice(total);

        Order saved = orderRepository.save(order);
        log.info("Sipariş oluşturuldu. id={}, toplam={}", saved.getId(), saved.getTotalPrice());
        notificationClient.send(saved.getId(), saved.getTotalPrice());

        return OrderResponse.from(saved);
    }

    public OrderResponse getById(Long id) {
        Order order = orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        return OrderResponse.from(order);
    }

    public List<OrderResponse> getAll() {
        return orderRepository.findAllWithItems().stream().map(OrderResponse::from).toList();
    }

    @Transactional
    public void cancel(Long id) {
        Order order = orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantity());
        }

        orderRepository.delete(order);
    }

}
