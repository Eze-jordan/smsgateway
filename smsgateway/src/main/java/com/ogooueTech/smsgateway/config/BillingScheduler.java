package com.ogooueTech.smsgateway.config;

import com.ogooueTech.smsgateway.model.BillingCalendar;
import com.ogooueTech.smsgateway.repository.BillingCalendarRepository;
import com.ogooueTech.smsgateway.service.BillingService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class BillingScheduler {

    private final BillingCalendarRepository calRepo;
    private final BillingService billingService;

    public BillingScheduler(BillingCalendarRepository calRepo, BillingService billingService) {
        this.calRepo = calRepo;
        this.billingService = billingService;
    }

    // Tous les jours à 02:15
    @Scheduled(cron = "0 15 2 * * *")
    public void runDaily() {
        var today = LocalDate.now();
        for (BillingCalendar cal : calRepo.findByInvoiceDate(today)) {
            billingService.generateMonthlyInvoices(cal.getExercice().getYear(), cal.getMonth());
        }
    }
}
