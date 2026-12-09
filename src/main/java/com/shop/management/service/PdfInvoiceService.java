package com.shop.management.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.shop.management.model.Sale;
import com.shop.management.model.SaleItem;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Service
public class PdfInvoiceService {

    public byte[] generateInvoicePdf(Sale sale) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 36, 36, 36, 36);
        PdfWriter.getInstance(document, out);
        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.DARK_GRAY);
        Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.GRAY);
        Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
        Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);

        Paragraph title = new Paragraph("ShopManager - Sales Invoice", titleFont);
        document.add(title);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");
        document.add(new Paragraph("Invoice #: " + sale.getInvoiceNumber() + "   |   Status: " + sale.getStatus(), boldFont));
        document.add(new Paragraph("Date: " + sale.getSaleDate().format(fmt), subtitleFont));
        document.add(new Paragraph("Billed To: " + sale.getCustomerName(), normalFont));
        document.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1f, 4f, 2f, 1.5f, 2f});

        addHeaderCell(table, "#", boldFont);
        addHeaderCell(table, "Product", boldFont);
        addHeaderCell(table, "Unit Price", boldFont);
        addHeaderCell(table, "Qty", boldFont);
        addHeaderCell(table, "Line Total", boldFont);

        int idx = 1;
        for (SaleItem item : sale.getItems()) {
            table.addCell(new Phrase(String.valueOf(idx++), normalFont));
            table.addCell(new Phrase(item.getProduct().getName() + " (" + item.getProduct().getSku() + ")", normalFont));
            table.addCell(rightCell("$" + item.getUnitPrice(), normalFont));
            table.addCell(rightCell(String.valueOf(item.getQuantity()), normalFont));
            table.addCell(rightCell("$" + item.getLineTotal(), normalFont));
        }

        document.add(table);
        document.add(Chunk.NEWLINE);

        PdfPTable summary = new PdfPTable(2);
        summary.setWidthPercentage(45);
        summary.setHorizontalAlignment(Element.ALIGN_RIGHT);
        addSummaryRow(summary, "Subtotal", "$" + sale.getSubtotal(), normalFont);
        addSummaryRow(summary, "Discount (" + sale.getDiscountPercent() + "%)", "-$" + sale.getDiscountAmount(), normalFont);
        addSummaryRow(summary, "Tax (" + sale.getTaxPercent() + "%)", "+$" + sale.getTaxAmount(), normalFont);
        addSummaryRow(summary, "Total Paid", "$" + sale.getTotalAmount(), boldFont);
        document.add(summary);

        document.close();
        return out.toByteArray();
    }

    private void addHeaderCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new Color(240, 242, 245));
        cell.setPadding(6);
        table.addCell(cell);
    }

    private PdfPCell rightCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cell.setPadding(5);
        return cell;
    }

    private void addSummaryRow(PdfPTable table, String label, String value, Font font) {
        PdfPCell l = new PdfPCell(new Phrase(label, font));
        l.setBorder(Rectangle.NO_BORDER);
        l.setPadding(4);
        PdfPCell v = new PdfPCell(new Phrase(value, font));
        v.setBorder(Rectangle.NO_BORDER);
        v.setHorizontalAlignment(Element.ALIGN_RIGHT);
        v.setPadding(4);
        table.addCell(l);
        table.addCell(v);
    }
}
