package com.smartinvoice.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.smartinvoice.entity.Invoice;
import com.smartinvoice.entity.InvoiceItem;
import com.smartinvoice.entity.Product;
import com.smartinvoice.repository.InvoiceItemRepository;
import com.smartinvoice.repository.InvoiceRepository;
import com.smartinvoice.repository.ProductRepository;
import com.smartinvoice.util.InvoiceRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.awt.Color;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final ProductRepository productRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceItemRepository invoiceItemRepository;

    // ==========================
    // CREATE INVOICE
    // ==========================
    public Invoice createInvoice(List<InvoiceRequest> itemsRequest) {

        double subtotal = 0;
        List<InvoiceItem> invoiceItems = new ArrayList<>();

        Invoice invoice = Invoice.builder()
                .createdAt(java.time.LocalDateTime.now())
                .build();

        invoiceRepository.save(invoice);

        for (InvoiceRequest request : itemsRequest) {

            Product product = productRepository.findById(request.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + request.getProductId()));

            if (product.getStock() < request.getQuantity()) {
                throw new RuntimeException("Not enough stock for product: " + product.getName());
            }

            double itemTotal = product.getPrice() * request.getQuantity();
            subtotal += itemTotal;

            product.setStock(product.getStock() - request.getQuantity());
            productRepository.save(product);

            InvoiceItem item = InvoiceItem.builder()
                    .invoice(invoice)
                    .product(product)
                    .quantity(request.getQuantity())
                    .price(itemTotal)
                    .build();

            invoiceItemRepository.save(item);
            invoiceItems.add(item);
        }

        double tax = subtotal * 0.10;
        double grandTotal = subtotal + tax;

        invoice.setTotal(subtotal);
        invoice.setTax(tax);
        invoice.setGrandTotal(grandTotal);
        invoice.setItems(invoiceItems);

        return invoiceRepository.save(invoice);
    }

    // ==========================
    // GET ALL INVOICES
    // ==========================
    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    // ==========================
    // INVOICE COUNT
    // ==========================
    public long getInvoiceCount() {
        return invoiceRepository.count();
    }

    // ==========================
    // PDF GENERATION
    // ==========================
    public byte[] generateInvoicePdf(Long id) {

        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found: " + id));

        try {
            Document document = new Document(PageSize.A4, 36, 36, 36, 36);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter.getInstance(document, baos);
            document.open();

            // FONTS
            Font titleFont = new Font(Font.HELVETICA, 22, Font.BOLD);
            Font labelFont = new Font(Font.HELVETICA, 12, Font.BOLD);
            Font normalFont = new Font(Font.HELVETICA, 12, Font.NORMAL);

            // HEADER
            Paragraph title = new Paragraph("SmartInvoice", titleFont);
            title.setSpacingAfter(10);
            document.add(title);

            Paragraph address = new Paragraph(
                    "123 Startup Street\nChennai, India\nsupport@smartinvoice.com",
                    normalFont
            );
            address.setSpacingAfter(20);
            document.add(address);

            // META
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

            PdfPTable meta = new PdfPTable(2);
            meta.setWidthPercentage(100);

            PdfPCell cell1 = new PdfPCell();
            cell1.setBorder(Rectangle.NO_BORDER);
            cell1.addElement(new Paragraph("Invoice ID", labelFont));
            cell1.addElement(new Paragraph(String.valueOf(invoice.getId()), normalFont));

            PdfPCell cell2 = new PdfPCell();
            cell2.setBorder(Rectangle.NO_BORDER);
            cell2.addElement(new Paragraph("Date", labelFont));
            cell2.addElement(new Paragraph(invoice.getCreatedAt().format(formatter), normalFont));

            meta.addCell(cell1);
            meta.addCell(cell2);
            meta.setSpacingAfter(15);
            document.add(meta);

            // TABLE
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{4, 1, 2, 2});

            Font headerFont = new Font(Font.HELVETICA, 12, Font.BOLD);

            String[] headers = {"Item", "Qty", "Unit Price", "Total"};
            for (String h : headers) {
                PdfPCell header = new PdfPCell(new Paragraph(h, headerFont));
                header.setBackgroundColor(new Color(33, 150, 243));
                header.setPadding(8);
                header.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(header);
            }

            for (InvoiceItem item : invoice.getItems()) {
                Product p = item.getProduct();

                table.addCell(new Paragraph(p.getName(), normalFont));
                table.addCell(new Paragraph(String.valueOf(item.getQuantity()), normalFont));
                table.addCell(new Paragraph("₹ " + p.getPrice(), normalFont));
                table.addCell(new Paragraph("₹ " + item.getPrice(), normalFont));
            }

            document.add(table);

            // SUMMARY
            PdfPTable summary = new PdfPTable(2);
            summary.setWidthPercentage(40);
            summary.setHorizontalAlignment(Element.ALIGN_RIGHT);

            addSummary(summary, "Subtotal", invoice.getTotal(), labelFont, normalFont);
            addSummary(summary, "Tax (10%)", invoice.getTax(), labelFont, normalFont);
            addSummary(summary, "Grand Total", invoice.getGrandTotal(), labelFont, normalFont);

            summary.setSpacingBefore(20);
            document.add(summary);

            document.close();
            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF", e);
        }
    }

    private void addSummary(PdfPTable table, String label, double amount, Font lFont, Font vFont) {
        PdfPCell c1 = new PdfPCell(new Paragraph(label, lFont));
        PdfPCell c2 = new PdfPCell(new Paragraph("₹ " + amount, vFont));

        c1.setBorder(Rectangle.NO_BORDER);
        c2.setBorder(Rectangle.NO_BORDER);

        table.addCell(c1);
        table.addCell(c2);
    }
}
