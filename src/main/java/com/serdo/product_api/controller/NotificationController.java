package com.serdo.product_api.controller;

import com.serdo.product_api.notification.NotificationSender;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class NotificationController {
    private final NotificationSender notificationSender;


    public NotificationController(@Qualifier("smsSender") NotificationSender notificationSender) {
        this.notificationSender = notificationSender;
    }

    @GetMapping("/notify")
    public String notifyUser() {
        return notificationSender.send("Mesaj Gönderildi");
    }
}
