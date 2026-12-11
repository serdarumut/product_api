package com.serdo.product_api.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.context.ApplicationContext;

import java.util.ArrayList;

import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;


@RestController
public class BeanController {

    private final ApplicationContext context;          // rafın kendisi

    public BeanController(ApplicationContext context) {  // her zamanki kalıp
        this.context = context;
    }

    @GetMapping("/beans")
    public List<String> beans() {
        List<String> result = new ArrayList<>();       // boş liste

        for (String name : context.getBeanDefinitionNames()) {   // raftaki her isim için
            if (!name.startsWith("org.springframework")) {        // Spring'in kendi iç bean'lerini atla
                result.add(name);                                  // kalanı listeye ekle
            }
        }
        return result;
    }
}
