package com.ogooueTech.smsgateway.controller;

import com.ogooueTech.smsgateway.model.Invoice;
import com.ogooueTech.smsgateway.repository.InvoiceRepository;
import com.ogooueTech.smsgateway.service.BillingService;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/V1/invoices")
public class InvoiceController {

    private final BillingService billingService;
    private final InvoiceRepository invoiceRepo;

    public InvoiceController(BillingService billingService, InvoiceRepository invoiceRepo) {
        this.billingService = billingService;
        this.invoiceRepo = invoiceRepo;
    }

    @PostMapping("/generate/{year}/{month}")
    public String generate(@PathVariable int year, @PathVariable int month) {
        int n = billingService.generateMonthlyInvoices(year, month);
        return "Factures générées: " + n;
    }

    @GetMapping
    public Page<Invoice> list(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "20") int size) {
        return invoiceRepo.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "generatedAt")));
    }
}
