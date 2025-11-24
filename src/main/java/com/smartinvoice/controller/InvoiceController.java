package com.smartinvoice.controller;

import com.smartinvoice.entity.Invoice;
import com.smartinvoice.service.InvoiceService;
import com.smartinvoice.util.InvoiceRequest;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/invoice")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class InvoiceController {

    private final InvoiceService invoiceService;

    // CREATE INVOICE
    @PostMapping("/create")
    public Invoice createInvoice(@RequestBody List<InvoiceRequest> request) {
        return invoiceService.createInvoice(request);
    }

    // GET ALL INVOICES
    @GetMapping("/all")
    public List<Invoice> getAllInvoices() {
        return invoiceService.getAllInvoices();
    }

    // INVOICE COUNT (Dashboard)
    @GetMapping("/count")
    public long getInvoiceCount() {
        return invoiceService.getInvoiceCount();
    }

    // DOWNLOAD PDF
    @GetMapping("/pdf/{id}")
    public ResponseEntity<byte[]> getInvoicePdf(@PathVariable Long id) {
        byte[] pdf = invoiceService.generateInvoicePdf(id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=invoice_" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
