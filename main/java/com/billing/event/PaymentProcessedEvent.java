package com.billing.event;

import com.billing.domain.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentProcessedEvent {
    private UUID paymentId;
    private UUID invoiceId;
    private PaymentStatus status;
}
