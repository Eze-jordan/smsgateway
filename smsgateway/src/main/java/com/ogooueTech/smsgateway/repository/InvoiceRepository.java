package com.ogooueTech.smsgateway.repository;

import com.ogooueTech.smsgateway.model.Invoice;
import com.ogooueTech.smsgateway.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {
    Optional<Invoice> findByClientAndExerciceYearAndMonth(Client c, Integer y, Integer m);
}
