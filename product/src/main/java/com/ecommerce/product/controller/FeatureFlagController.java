package com.ecommerce.product.controller;

import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RefreshScope
@RequestMapping("/api/v1/flags")
public class FeatureFlagController {

    @Value("${feature-flags.passkeys}")
    private Boolean flag;

    @GetMapping
    public ResponseEntity<@NonNull Boolean> getFeatureFlags() {
        return ResponseEntity.ok(flag);
    }

}
