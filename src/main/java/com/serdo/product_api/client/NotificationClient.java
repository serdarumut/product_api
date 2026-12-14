package com.serdo.product_api.client;

import com.serdo.product_api.dto.NotificationRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationClient {

    private final RestClient restClient;

    public void send(Long orderId, double totalPrice) {
        try {
            restClient.post()
                    .uri("/notifications")
                    .body(new NotificationRequest(orderId, totalPrice))
                    .retrieve()
                    .toBodilessEntity();
            log.info("Bildirim servisine iletildi: sipariş {}", orderId);
        }catch (RestClientException ex){
            log.warn("Bildirim Gönderilemedi: siparis {}  ({})", orderId, ex.getMessage());
        }

    }
}
