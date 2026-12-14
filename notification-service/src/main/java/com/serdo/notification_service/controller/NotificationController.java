package com.serdo.notification_service.controller;

import com.serdo.notification_service.dto.NotificationRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class NotificationController {

    @PostMapping("/notifications")
    public ResponseEntity<Void> send(@Valid @RequestBody NotificationRequest request){
        log.info("Bildirim gönderildi: sipariş {} (toplam: {})", request.orderId(), request.totalPrice());
        return ResponseEntity.accepted().build();
    }
}

