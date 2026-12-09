package com.shop.management.service;

import com.shop.management.model.Sale;
import com.shop.management.model.SaleItem;
import com.shop.management.repository.SaleRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class ReportService {

    private final SaleRepository saleRepository;

    public ReportService(SaleRepository saleRepository) {
        this.saleRepository = saleRepository;
    }

    public record TopProductRow(String sku, String name, int quantitySold, BigDecimal revenue, BigDecimal profit) {}

    public record SalesReport(
            LocalDate startDate,
            LocalDate endDate,
            List<Sale> sales,
            long completedCount,
            long returnedCount,
            BigDecimal totalRevenue,
            BigDecimal totalCost,
            BigDecimal totalProfit,
            List<TopProductRow> topProducts
    ) {}

    public SalesReport generateReport(LocalDate startDate, LocalDate endDate) {
        LocalDate effectiveStart = startDate != null ? startDate : LocalDate.now().withDayOfMonth(1);
        LocalDate effectiveEnd = endDate != null ? endDate : LocalDate.now();
        if (effectiveEnd.isBefore(effectiveStart)) {
            effectiveEnd = effectiveStart;
        }

        LocalDateTime from = effectiveStart.atStartOfDay();
        LocalDateTime to = effectiveEnd.plusDays(1).atStartOfDay();
        List<Sale> sales = saleRepository.findBySaleDateBetweenOrderBySaleDateDesc(from, to);

        long completedCount = 0;
        long returnedCount = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;
        BigDecimal totalProfit = BigDecimal.ZERO;

        Map<String, TopProductRow> productMap = new LinkedHashMap<>();

        for (Sale s : sales) {
            if (s.isReturned()) {
                returnedCount++;
                continue;
            }
            completedCount++;
            totalRevenue = totalRevenue.add(s.getTotalAmount());
            totalCost = totalCost.add(s.getTotalCost());
            totalProfit = totalProfit.add(s.getTotalProfit());

            for (SaleItem item : s.getItems()) {
                String sku = item.getProduct().getSku();
                TopProductRow prev = productMap.get(sku);
                if (prev == null) {
                    productMap.put(sku, new TopProductRow(
                            sku, item.getProduct().getName(), item.getQuantity(),
                            item.getLineTotal(), item.getLineProfit()));
                } else {
                    productMap.put(sku, new TopProductRow(
                            sku, prev.name(),
                            prev.quantitySold() + item.getQuantity(),
                            prev.revenue().add(item.getLineTotal()),
                            prev.profit().add(item.getLineProfit())));
                }
            }
        }

        List<TopProductRow> topProducts = productMap.values().stream()
                .sorted(Comparator.comparingInt(TopProductRow::quantitySold).reversed())
                .toList();

        return new SalesReport(
                effectiveStart, effectiveEnd, sales,
                completedCount, returnedCount,
                totalRevenue, totalCost, totalProfit, topProducts);
    }

    public String toCsv(SalesReport report) {
        StringBuilder sb = new StringBuilder();
        sb.append("Invoice Number,Date,Customer,Status,Subtotal,Discount,Tax,Total Amount,Cost,Net Profit\n");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Sale s : report.sales()) {
            sb.append(escapeCsv(s.getInvoiceNumber())).append(',')
              .append(escapeCsv(s.getSaleDate().format(fmt))).append(',')
              .append(escapeCsv(s.getCustomerName())).append(',')
              .append(escapeCsv(s.getStatus())).append(',')
              .append(s.getSubtotal()).append(',')
              .append(s.getDiscountAmount()).append(',')
              .append(s.getTaxAmount()).append(',')
              .append(s.getTotalAmount()).append(',')
              .append(s.getTotalCost()).append(',')
              .append(s.getTotalProfit()).append('\n');
        }
        return sb.toString();
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
