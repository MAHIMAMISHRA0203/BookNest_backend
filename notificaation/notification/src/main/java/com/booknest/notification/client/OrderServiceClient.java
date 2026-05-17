package com.booknest.notification.client;

import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;

import java.time.Duration;

@Component
@Slf4j
public class OrderServiceClient {

    private final WebClient.Builder webClientBuilder;

    public OrderServiceClient(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    public OrderSummary fetchOrderSummary(Long orderId) {
        if (orderId == null) {
            return null;
        }

        try {
            return webClientBuilder.build()
                    .get()
                    .uri("http://order-service/api/v1/orders/{orderId}", orderId)
                    .retrieve()
                    .bodyToMono(OrderSummary.class)
                    .timeout(Duration.ofSeconds(3))
                    .block();
        } catch (WebClientException | IllegalStateException ex) {
            log.warn("Order enrichment failed for orderId={}", orderId, ex);
            return null;
        }
    }

    @Data
    @Builder
    public static class OrderSummary {
        private Long orderId;
        private Double amountPaid;
        private String orderStatus;
    }
}
