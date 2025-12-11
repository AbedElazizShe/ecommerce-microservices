package com.ecommerce.order.client;


import com.ecommerce.order.exception.NotFoundException;
import io.micrometer.observation.ObservationRegistry;
import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.propagation.Propagator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.support.WebClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;
import reactor.core.publisher.Mono;

@Configuration
public class ProductServiceClientConfig {

    //    Zipkin traces
    @Autowired(required = false)
    private ObservationRegistry observationRegistry;
    @Autowired(required = false)
    private Tracer tracer;
    @Autowired(required = false)
    private Propagator propagator;

    @Bean
    @LoadBalanced
    public WebClient.Builder webClientBuilder() {
        WebClient.Builder webClientBuilder = WebClient.builder();
        if (observationRegistry != null) {
            webClientBuilder.observationRegistry(observationRegistry);
        }

        // Add custom interceptor for tracing
        if (tracer != null && propagator != null) {
            webClientBuilder.filter(tracingInterceptor());
        }

        return webClientBuilder;
    }


    @Bean
    public ProductServiceClient productServiceClient(WebClient.Builder builder) {
        WebClient webClient = builder
                .baseUrl("http://product-service")
                .defaultStatusHandler(HttpStatusCode::is4xxClientError, response ->
                        Mono.error(new NotFoundException("Product not found")))
                .build();
        WebClientAdapter adapter = WebClientAdapter.create(webClient);

        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(adapter).build();

        return factory.createClient(ProductServiceClient.class);
    }

    private ExchangeFilterFunction tracingInterceptor() {
        return ExchangeFilterFunction.ofRequestProcessor(request -> {
            if (tracer == null || propagator == null) {
                return Mono.just(request);
            }

            // Get current span
            var span = tracer.currentSpan();
            if (span == null) {
                return Mono.just(request);
            }

            // Create new request with trace headers
            ClientRequest.Builder requestBuilder = ClientRequest.from(request);

            // Inject trace context into headers
            propagator.inject(span.context(), requestBuilder, (builder, key, value) -> {
                assert builder != null;
                builder.header(key, value);
            });

            return Mono.just(requestBuilder.build());
        });
    }
}
