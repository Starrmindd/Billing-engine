package com.billing.repository;

import com.billing.domain.Invoice;
import com.billing.domain.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {
    Optional<Invoice> findByIdempotencyKey(String idempotencyKey);
    List<Invoice> findByCustomerId(String customerId);
    List<Invoice> findByStatus(InvoiceStatus status);
}
