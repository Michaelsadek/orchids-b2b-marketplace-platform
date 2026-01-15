package com.tradehub.marketplace.repository;

import com.tradehub.marketplace.entity.Invoice;
import com.tradehub.marketplace.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByCompany(Company company);

    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);
}
