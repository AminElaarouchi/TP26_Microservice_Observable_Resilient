package com.example.bookservice.web;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InstanceController {
    @Value("${server.port}") private int port;

    @GetMapping("/api/debug/instance")
    public Map<String, Object> instance() {
        return Map.of("instance", System.getenv().getOrDefault("HOSTNAME", "local"), "internalPort", port);
    }
}
