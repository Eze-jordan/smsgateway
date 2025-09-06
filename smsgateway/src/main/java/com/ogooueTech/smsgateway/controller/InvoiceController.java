package com.ogooueTech.smsgateway.controller;

import com.ogooueTech.smsgateway.service.InvoiceAppService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/V1/billing/factures")
public class InvoiceController {

    private final InvoiceAppService invoiceAppService;

    public InvoiceController(InvoiceAppService invoiceAppService) {
        this.invoiceAppService = invoiceAppService;
    }

    /**
     * Prévisualiser/Telecharger le PDF d'une facture
     */
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> getPdf(@PathVariable String id) {
        byte[] pdf = invoiceAppService.generatePdf(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"facture-" + id + ".pdf\"")
                .body(pdf);
    }

    /**
     * Générer et envoyer la facture par email au client
     */
    @PostMapping("/{id}/send")
    public ResponseEntity<String> sendByEmail(@PathVariable String id) {
        invoiceAppService.sendPdfByEmail(id);
        return ResponseEntity.ok("Facture envoyée par email.");
    }
}
