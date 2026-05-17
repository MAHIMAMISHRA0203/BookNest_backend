package com.booknest.order.client;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;

import java.time.Duration;

@Component
@Slf4j
public class BookServiceClient {

    private final WebClient.Builder webClientBuilder;

    public BookServiceClient(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    public BookSummary getBookById(Long bookId) {
        try {
            return webClientBuilder.build()
                    .get()
                    .uri("http://book-service/api/v1/books/{bookId}", bookId)
                    .retrieve()
                    .bodyToMono(BookSummary.class)
                    .timeout(Duration.ofSeconds(3))
                    .block();
        } catch (WebClientException | IllegalStateException ex) {
            log.warn("Unable to fetch book details from book-service for bookId={}", bookId, ex);
            return null;
        }
    }

    @Data
    public static class BookSummary {
        private Long bookId;
        private String title;
        private String author;
        private Double price;
        private Integer stock;
        private String coverImageUrl;
        private Boolean active;
    }
}
