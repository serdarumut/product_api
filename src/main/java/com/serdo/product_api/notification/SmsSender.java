package com.serdo.product_api.notification;

import org.springframework.stereotype.Component;

@Component
public class SmsSender implements NotificationSender {

    @Override
    public String send(String message) {
        return "Sms Gönderildi: " + message;
    }
}
