package com.booknest.order.messaging;

import lombok.*;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderPlacedEvent implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long orderId;
    private Long userId;
    private String userEmail;
    private Double amountPaid;
    private String modeOfPayment;
    private String orderStatus;
    private String message;
}
