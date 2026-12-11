package com.serdo.product_api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(String welcomeMessage, String supportEmail) {

}
