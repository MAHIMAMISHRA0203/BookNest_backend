package com.booknest.notification.messaging;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderPlacedEvent {
    private Long orderId;
    private Long userId;
    private String userEmail;
    private Double amountPaid;
    private String modeOfPayment;
    private String orderStatus;
    private String message;
}
