package com.billing.service;

import com.billing.domain.Invoice;
import com.billing.domain.InvoiceStatus;
import com.billing.domain.Payment;
import com.billing.domain.PaymentStatus;
import com.billing.dto.CreatePaymentRequest;
import com.billing.event.PaymentProcessedEvent;
import com.billing.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final InvoiceService invoiceService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public Payment processPayment(CreatePaymentRequest request) {
        // Idempotency: return existing payment if key already used
        return paymentRepository.findByIdempotencyKey(request.getIdempotencyKey())
                .orElseGet(() -> {
                    Invoice invoice = invoiceService.getInvoice(request.getInvoiceId());

                    if (invoice.getStatus() == InvoiceStatus.PAID) {
                        throw new IllegalStateException("Invoice already paid: " + invoice.getId());
                    }

                    Payment payment = new Payment();
                    payment.setIdempotencyKey(request.getIdempotencyKey());
                    payment.setInvoice(invoice);
                    payment.setAmount(invoice.getAmount());
                    payment.setCurrency(invoice.getCurrency());
                    payment.setStatus(PaymentStatus.PROCESSING);

                    Payment saved = paymentRepository.save(payment);

                    // Simulate gateway call — replace with real gateway integration
                    boolean success = simulateGateway(saved);

                    if (success) {
                        saved.setStatus(PaymentStatus.SUCCEEDED);
                        saved.setGatewayReference(UUID.randomUUID().toString());
                        invoiceService.updateStatus(invoice.getId(), InvoiceStatus.PAID);
                    } else {
                        saved.setStatus(PaymentStatus.FAILED);
                        saved.setFailureReason("Gateway declined");
                        invoiceService.updateStatus(invoice.getId(), InvoiceStatus.FAILED);
                    }

                    Payment result = paymentRepository.save(saved);
                    log.info("Payment {} status: {}", result.getId(), result.getStatus());

                    kafkaTemplate.send("payment.processed",
                            result.getId().toString(),
                            new PaymentProcessedEvent(result.getId(), invoice.getId(), result.getStatus()));

                    return result;
                });
    }

    @Transactional(readOnly = true)
    public Payment getPayment(UUID id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + id));
    }

    private boolean simulateGateway(Payment payment) {
        // Stub — wire in your actual payment gateway here
        return true;
    }
}
