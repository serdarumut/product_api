package com.serdo.product_api.controller;

import com.serdo.product_api.config.AppProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class HelloController {

    private final AppProperties appProperties;

    @GetMapping("/hello")
    public String hello() {
        return appProperties.welcomeMessage();
    }
}
