package com.samyak.vibesiteai.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/api/health")
    public String healthCheck() {
        return "Application is running";
    }
// temporary endpoint ot check the : internal server error
//    @GetMapping("/api/test-error")
//    public String testError() {
//        throw new RuntimeException("Simulated unexpected error");
//    }
}