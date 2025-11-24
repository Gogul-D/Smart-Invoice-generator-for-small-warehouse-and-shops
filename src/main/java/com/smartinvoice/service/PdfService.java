package com.smartinvoice.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.smartinvoice.entity.Invoice;
import com.smartinvoice.entity.InvoiceItem;
import com.smartinvoice.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.awt.Color; // ONLY Color from AWT
import java.io.ByteArrayOutputStream;

@Service
@RequiredArgsConstructor
public class PdfService {

    private final InvoiceRepository invoiceRepository;

    public byte[] generateInvoicePdf(Long invoiceId) {

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

        Document document = new Document(PageSize.A4);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, outputStream);
            document.open();

            // ================= HEADER =================
            com.lowagie.text.Font titleFont =
                    new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA, 20, com.lowagie.text.Font.BOLD);

            Paragraph title = new Paragraph("SMARTINVOICE", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(new Paragraph("Invoice ID: " + invoiceId));
            document.add(new Paragraph("Date: " + invoice.getCreatedAt()));
            document.add(new Paragraph(" "));

            // ================= TABLE =================
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10);

            addTableHeader(table, "Product");
            addTableHeader(table, "Quantity");
            addTableHeader(table, "Price");
            addTableHeader(table, "Total");

            for (InvoiceItem item : invoice.getItems()) {
                table.addCell(item.getProduct().getName());
                table.addCell(item.getQuantity().toString());
                table.addCell(item.getProduct().getPrice().toString());
                table.addCell(item.getPrice().toString());
            }

            document.add(table);

            // ================= SUMMARY =================
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Subtotal: " + invoice.getTotal()));
            document.add(new Paragraph("Tax (10%): " + invoice.getTax()));
            document.add(new Paragraph("Grand Total: " + invoice.getGrandTotal()));

            document.add(new Paragraph(" "));
            com.lowagie.text.Font footerFont =
                    new com.lowagie.text.Font(com.lowagie.text.Font.COURIER, 12);

            Paragraph footer = new Paragraph("Thank you for your purchase!", footerFont);
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

            document.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return outputStream.toByteArray();
    }

    private void addTableHeader(PdfPTable table, String headerTitle) {
        PdfPCell header = new PdfPCell();
        header.setBackgroundColor(new Color(220, 220, 220)); // Light gray
        header.setPhrase(new Phrase(headerTitle));
        table.addCell(header);
    }
}
