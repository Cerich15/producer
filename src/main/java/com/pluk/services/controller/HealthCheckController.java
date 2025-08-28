package com.pluk.services;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.PostConstruct;


@RestController
public class HealthCheckController {
    private static final Logger LOGGER = LoggerFactory.getLogger(HealthCheckController.class);

    
    @PostConstruct
    public void init() {
        LOGGER.info("HealthCheckController has been initialized.");
    }

    @GetMapping("/health")
    public Map<String, Object> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        try {
            response.put("status", "Service is up");
            response.put("isSuccess", true);
        } catch (Exception e) {
            response.put("status", "Error");
            response.put("isSuccess", false);
            response.put("error", e.getMessage());
            LOGGER.error("Services Error: {}", e.getMessage());
        }

        return response;
    }
}