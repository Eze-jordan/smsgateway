package com.ogooueTech.smsgateway.controller;

import com.ogooueTech.smsgateway.service.InvoiceAppService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Swagger OpenAPI
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/V1/billing/factures")
@Tag(name = "Invoices", description = "Endpoints for invoice management (PDF preview/download, send by email)")
public class InvoiceController {

    private final InvoiceAppService invoiceAppService;

    public InvoiceController(InvoiceAppService invoiceAppService) {
        this.invoiceAppService = invoiceAppService;
    }

    /**
     * Preview or download an invoice as PDF
     */
    @GetMapping("/{id}/pdf")
    @Operation(summary = "Get invoice PDF (preview/download)", tags = "Invoices")
    public ResponseEntity<byte[]> getPdf(@PathVariable String id) {
        byte[] pdf = invoiceAppService.generatePdf(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"invoice-" + id + ".pdf\"")
                .body(pdf);
    }

    /**
     * Generate and send the invoice PDF by email to the client
     */
    @PostMapping("/{id}/send")
    @Operation(summary = "Send invoice by email", tags = "Invoices")
    public ResponseEntity<String> sendByEmail(@PathVariable String id) {
        invoiceAppService.sendPdfByEmail(id);
        return ResponseEntity.ok("Invoice sent by email.");
    }
}
