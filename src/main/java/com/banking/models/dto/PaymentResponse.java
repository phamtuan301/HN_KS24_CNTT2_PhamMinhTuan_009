package com.banking.models.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponse {
    private Long transactionId;
    private BigDecimal amount;
    private BigDecimal cashbackPercent;
    private BigDecimal cashbackAmount;
    private BigDecimal rewardPointReceived;
    private BigDecimal totalDeducted;
    private String category;
    private LocalDateTime paymentTime;
}
