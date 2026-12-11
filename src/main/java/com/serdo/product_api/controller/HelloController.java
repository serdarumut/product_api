package com.serdo.product_api.controller;

import java.time.Clock;

import com.serdo.product_api.config.AppProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;


@RestController
public class HelloController {
    private final Clock clock;
    private final AppProperties appProperties;

    public HelloController(Clock clock, AppProperties appProperties) {
        this.clock = clock;
        this.appProperties = appProperties;
    }

    @GetMapping("/hello")
    public String hello() {
        return appProperties.welcomeMessage();
    }



    @GetMapping("/about")
    public String about() {
        return "Destek: " + appProperties.supportEmail();
    }


    @GetMapping("/time")
    public String time() {
        return "Sunucu saati : " + LocalDateTime.now(clock);
    }
}
