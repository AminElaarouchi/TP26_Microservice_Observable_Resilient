package com.example.bookservice;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.bookservice.service.PricingClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.profiles.active=dev",
        "pricing.base-url=http://127.0.0.1:1"
})
class PricingFallbackIntegrationTest {
    @Autowired PricingClient pricing;

    @Test
    void pricingFailureReturnsFallback() {
        assertEquals(0.0, pricing.getPrice(1L));
    }
}
