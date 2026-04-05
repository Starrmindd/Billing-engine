package com.billing.service;

import com.billing.domain.Invoice;
import com.billing.domain.InvoiceStatus;
import com.billing.dto.CreateInvoiceRequest;
import com.billing.event.InvoiceCreatedEvent;
import com.billing.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final IdempotencyService idempotencyService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public Invoice createInvoice(CreateInvoiceRequest request) {
        // Idempotency check — return existing if already processed
        return invoiceRepository.findByIdempotencyKey(request.getIdempotencyKey())
                .orElseGet(() -> {
                    Invoice invoice = new Invoice();
                    invoice.setIdempotencyKey(request.getIdempotencyKey());
                    invoice.setCustomerId(request.getCustomerId());
                    invoice.setAmount(request.getAmount());
                    invoice.setCurrency(request.getCurrency());
                    invoice.setStatus(InvoiceStatus.PENDING);

                    Invoice saved = invoiceRepository.save(invoice);
                    log.info("Invoice created: {}", saved.getId());

                    kafkaTemplate.send("invoice.created",
                            saved.getId().toString(),
                            new InvoiceCreatedEvent(saved.getId(), saved.getCustomerId(), saved.getAmount(), saved.getCurrency()));

                    return saved;
                });
    }

    @Transactional(readOnly = true)
    public Invoice getInvoice(UUID id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invoice not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<Invoice> getInvoicesByCustomer(String customerId) {
        return invoiceRepository.findByCustomerId(customerId);
    }

    @Transactional
    public Invoice updateStatus(UUID id, InvoiceStatus status) {
        Invoice invoice = getInvoice(id);
        invoice.setStatus(status);
        return invoiceRepository.save(invoice);
    }
}
