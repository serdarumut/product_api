package com.serdo.notification_service.consumer;

import com.serdo.notification_service.dto.NotificationRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderCreatedConsumer {

    @KafkaListener(topics = "order-created")
    public void onOrderCreated(NotificationRequest request) {
        log.info("Bildirim gönderildi: sipariş {} (toplam: {})", request.orderId(), request.totalPrice());
    }
}
