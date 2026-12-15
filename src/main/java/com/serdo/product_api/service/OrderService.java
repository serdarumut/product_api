package com.serdo.product_api.service;

import com.serdo.product_api.dto.OrderItemRequest;
import com.serdo.product_api.dto.OrderRequest;
import com.serdo.product_api.dto.OrderResponse;
import com.serdo.product_api.event.OrderCreatedEvent;
import com.serdo.product_api.exception.InsufficientStockException;
import com.serdo.product_api.exception.OrderNotFoundException;
import com.serdo.product_api.exception.ProductNotFoundException;
import com.serdo.product_api.model.AppUser;
import com.serdo.product_api.model.Order;
import com.serdo.product_api.model.OrderItem;
import com.serdo.product_api.model.Product;
import com.serdo.product_api.repository.OrderRepository;
import com.serdo.product_api.repository.ProductRepository;
import com.serdo.product_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.cache.annotation.CacheEvict;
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
    private final UserRepository userRepository;
    private final Clock clock;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public OrderResponse create(OrderRequest request, String username) {
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Kullanici bulunamadi: " + username));

        Order order = new Order();
        order.setUser(user);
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
        log.info("Sipariş oluşturuldu. id={}, kullanici={}, toplam={}", saved.getId(), username, saved.getTotalPrice());
        eventPublisher.publishEvent(new OrderCreatedEvent(saved.getId(), saved.getTotalPrice()));

        return OrderResponse.from(saved);
    }

    public OrderResponse getById(Long id, String username, boolean admin) {
        return OrderResponse.from(findAccessibleOrder(id, username, admin));
    }

    public List<OrderResponse> getAll(String username, boolean admin) {
        List<Order> orders = admin
                ? orderRepository.findAllWithItems()
                : orderRepository.findAllByUsernameWithItems(username);
        return orders.stream().map(OrderResponse::from).toList();
    }

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public void cancel(Long id, String username, boolean admin) {
        Order order = findAccessibleOrder(id, username, admin);

        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantity());
        }

        orderRepository.delete(order);
    }

    private Order findAccessibleOrder(Long id, String username, boolean admin) {
        Order order = orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        boolean owner = order.getUser() != null && order.getUser().getUsername().equals(username);
        if (!admin && !owner) {
            throw new OrderNotFoundException(id);
        }
        return order;
    }
}
