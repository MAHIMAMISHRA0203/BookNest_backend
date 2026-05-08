package com.booknest.wallet.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "wallet_statements")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Statement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long statementId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType transactionType;

    @Column(nullable = false)
    private Double amount;

    @Column(nullable = false)
    private LocalDateTime dateTime;

    private Long orderId;

    private String transactionRemarks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wallet_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Wallet wallet;

    @PrePersist
    protected void onCreate() {
        dateTime = LocalDateTime.now();
    }

    public enum TransactionType { DEPOSIT, WITHDRAWAL }
}
