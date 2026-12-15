package com.serdo.product_api.event;

import com.serdo.product_api.config.KafkaConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCreatedListener {

    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderCreated(OrderCreatedEvent event) {
        kafkaTemplate.send(KafkaConfig.ORDER_CREATED_TOPIC, String.valueOf(event.orderId()), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Kafka'ya gonderilemedi: siparis {}", event.orderId(), ex);
                    } else {
                        log.info("Kafka'ya gonderildi: siparis {}", event.orderId());
                    }
                });
    }
}
