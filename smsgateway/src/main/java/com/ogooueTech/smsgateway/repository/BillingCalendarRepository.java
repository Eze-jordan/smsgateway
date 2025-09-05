package com.ogooueTech.smsgateway.repository;

import com.ogooueTech.smsgateway.model.BillingCalendar;
import com.ogooueTech.smsgateway.model.Exercice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BillingCalendarRepository extends JpaRepository<BillingCalendar, UUID> {
    Optional<BillingCalendar> findByExerciceAndMonth(Exercice exo, Integer month);
    List<BillingCalendar> findByInvoiceDate(LocalDate date);
}
