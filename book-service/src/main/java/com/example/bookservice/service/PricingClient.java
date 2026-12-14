package com.example.bookservice.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class PricingClient {
    private final RestTemplate rest;
    private final String baseUrl;

    public PricingClient(RestTemplate rest, @Value("${pricing.base-url}") String baseUrl) {
        this.rest = rest;
        this.baseUrl = baseUrl;
    }

    @Retry(name = "pricing", fallbackMethod = "fallbackPrice")
    @CircuitBreaker(name = "pricing")
    public double getPrice(long bookId) {
        Double value = rest.getForObject(baseUrl + "/api/prices/" + bookId, Double.class);
        if (value == null) throw new IllegalStateException("Prix absent");
        return value;
    }

    public double fallbackPrice(long bookId, Throwable error) {
        return 0.0;
    }
}
