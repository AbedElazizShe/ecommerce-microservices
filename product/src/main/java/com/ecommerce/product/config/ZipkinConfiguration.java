package com.ecommerce.product.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import zipkin2.reporter.Sender;
import zipkin2.reporter.urlconnection.URLConnectionSender;

@Configuration
public class ZipkinConfiguration {

    @Value("${management.zipkin.tracing.endpoint}")
    private String zipkinUrl;

    @Bean
    public Sender sender() {
        return URLConnectionSender.newBuilder()
                .endpoint(zipkinUrl)
                .connectTimeout(30000)  // 30 seconds
                .readTimeout(60000)     // 60 seconds
                .build();
    }
}