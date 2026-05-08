package com.booknest.wallet.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

public class WalletDto {

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class WalletResponse {
        private Long walletId;
        private Long userId;
        private Double currentBalance;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class StatementResponse {
        private Long statementId;
        private String transactionType;
        private Double amount;
        private LocalDateTime dateTime;
        private Long orderId;
        private String transactionRemarks;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class WalletWithStatementsResponse {
        private Long walletId;
        private Long userId;
        private Double currentBalance;
        private List<StatementResponse> statements;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class AddMoneyRequest {
        @NotNull @Positive(message = "Amount must be positive")
        private Double amount;
        private String remarks;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class DeductMoneyRequest {
        @NotNull @Positive(message = "Amount must be positive")
        private Double amount;
        private Long orderId;
        private String remarks;
    }
}
