package com.example.pricing;

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/prices")
public class PricingController {
    private final AtomicBoolean failure = new AtomicBoolean(false);

    @GetMapping("/{bookId}")
    public double price(@PathVariable long bookId) {
        if (failure.get()) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Pricing indisponible");
        return 20.0 + bookId;
    }

    @PutMapping("/failure/{enabled}")
    public Map<String, Boolean> setFailure(@PathVariable boolean enabled) {
        failure.set(enabled);
        return Map.of("failure", enabled);
    }
}
