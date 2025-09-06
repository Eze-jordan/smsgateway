package com.ogooueTech.smsgateway.controller;

import com.ogooueTech.smsgateway.dtos.BillingCalendarUpsertRequest;
import com.ogooueTech.smsgateway.model.BillingCalendar;
import com.ogooueTech.smsgateway.repository.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/V1/billing-calendar")
public class BillingCalendarController {

    private final ExerciceRepository exoRepo;
    private final BillingCalendarRepository calRepo;

    public BillingCalendarController(ExerciceRepository exoRepo, BillingCalendarRepository calRepo) {
        this.exoRepo = exoRepo;
        this.calRepo = calRepo;
    }

    @PostMapping("/upsert")
    public BillingCalendar upsert(@RequestBody BillingCalendarUpsertRequest body) {
        var exo = exoRepo.findByYear(body.year())
                .orElseThrow(() -> new IllegalArgumentException("Exercice introuvable: " + body.year()));

        if (body.month() == null || body.month() < 1 || body.month() > 12)
            throw new IllegalArgumentException("month invalide (1..12)");
        if (body.startDate() == null || body.endDate() == null || body.invoiceDate() == null)
            throw new IllegalArgumentException("Dates requises");
        if (body.startDate().isAfter(body.endDate()))
            throw new IllegalArgumentException("startDate > endDate");

        var cal = calRepo.findByExerciceAndMonth(exo, body.month()).orElseGet(BillingCalendar::new);
        cal.setExercice(exo);
        cal.setMonth(body.month());
        cal.setStartDate(body.startDate());
        cal.setEndDate(body.endDate());
        cal.setInvoiceDate(body.invoiceDate());
        return calRepo.save(cal);
    }
}
