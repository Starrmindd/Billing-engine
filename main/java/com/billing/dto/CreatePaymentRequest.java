package com.billing.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.UUID;

@Data
public class CreatePaymentRequest {

    @NotBlank
    private String idempotencyKey;

    private UUID invoiceId;
}
