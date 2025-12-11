package com.example.orderservice.controller;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

@RestController
@RequestMapping("/api")
public class OrderController {
    private final WebClient webClient;
    private static final String ORDER_SERVICE = "orderService";

    public OrderController(WebClient webClient) {
        this.webClient = webClient;
    }
    private Integer attempt =1;
    @GetMapping("order")
    @Retry(name = ORDER_SERVICE, fallbackMethod = "orderFallback")
    @CircuitBreaker(name = ORDER_SERVICE, fallbackMethod = "orderFallback")
    public String getOrderDetails() {

        System.out.println(attempt++);
        return webClient.get()
                .uri("http://localhost:7122/api/item")
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }
    @GetMapping("orderRetry")
    @Retry(name = ORDER_SERVICE, fallbackMethod = "orderFallback")
    public String getOrderDetailsRetry() {
        System.out.println(attempt++);
        return webClient.get()
                .uri("http://localhost:7122/api/item")
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }

    public String  orderFallback(Throwable ex) {
        attempt =1;
        return "The Item service is down";
    }
}
