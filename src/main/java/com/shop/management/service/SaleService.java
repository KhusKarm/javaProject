package com.shop.management.service;

import com.shop.management.model.Product;
import com.shop.management.model.Sale;
import com.shop.management.model.SaleItem;
import com.shop.management.repository.ProductRepository;
import com.shop.management.repository.SaleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class SaleService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;

    public SaleService(SaleRepository saleRepository, ProductRepository productRepository) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
    }

    public List<Sale> findAll() {
        return saleRepository.findAllByOrderBySaleDateDesc();
    }

    public List<Sale> findRecent() {
        return saleRepository.findTop5ByOrderBySaleDateDesc();
    }

    public Sale findById(Long id) {
        return saleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Sale invoice not found: " + id));
    }

    @Transactional
    public Sale createSale(String customerName, BigDecimal discountPercent, BigDecimal taxPercent,
                           List<Long> productIds, List<Integer> quantities) {
        if (productIds == null || quantities == null || productIds.isEmpty()) {
            throw new IllegalArgumentException("Please add at least one product to the sale.");
        }

        // Aggregate quantities per product in case the same product is selected twice
        Map<Long, Integer> requestedQuantities = new LinkedHashMap<>();
        for (int i = 0; i < productIds.size(); i++) {
            Long pid = productIds.get(i);
            Integer qty = i < quantities.size() ? quantities.get(i) : null;
            if (pid == null) {
                continue;
            }
            if (qty == null || qty < 1) {
                throw new IllegalArgumentException("Quantity for each selected product must be at least 1.");
            }
            requestedQuantities.merge(pid, qty, Integer::sum);
        }

        if (requestedQuantities.isEmpty()) {
            throw new IllegalArgumentException("Please select at least one valid product.");
        }

        BigDecimal safeDiscount = normalizePercent(discountPercent, "Discount");
        BigDecimal safeTax = normalizePercent(taxPercent, "Tax");

        Sale sale = new Sale();
        sale.setInvoiceNumber(generateInvoiceNumber());
        sale.setCustomerName((customerName == null || customerName.isBlank()) ? "Walk-in Customer" : customerName.trim());
        sale.setSaleDate(LocalDateTime.now());
        sale.setDiscountPercent(safeDiscount);
        sale.setTaxPercent(safeTax);

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : requestedQuantities.entrySet()) {
            Product product = productRepository.findById(entry.getKey())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found: " + entry.getKey()));
            int qty = entry.getValue();

            if (product.getStockQuantity() < qty) {
                throw new IllegalStateException(
                        "Insufficient stock for '" + product.getName() + "'. Available: "
                                + product.getStockQuantity() + ", requested: " + qty);
            }

            product.setStockQuantity(product.getStockQuantity() - qty);
            productRepository.save(product);

            BigDecimal lineTotal = product.getSellingPrice().multiply(BigDecimal.valueOf(qty));
            BigDecimal lineCost = product.getCostPrice().multiply(BigDecimal.valueOf(qty));
            BigDecimal lineProfit = lineTotal.subtract(lineCost);

            SaleItem item = new SaleItem();
            item.setProduct(product);
            item.setQuantity(qty);
            item.setUnitPrice(product.getSellingPrice());
            item.setUnitCost(product.getCostPrice());
            item.setLineTotal(lineTotal);
            item.setLineProfit(lineProfit);
            sale.addItem(item);

            subtotal = subtotal.add(lineTotal);
            totalCost = totalCost.add(lineCost);
        }

        BigDecimal discountAmount = subtotal.multiply(safeDiscount).divide(HUNDRED, 2, RoundingMode.HALF_UP);
        BigDecimal taxableAmount = subtotal.subtract(discountAmount);
        BigDecimal taxAmount = taxableAmount.multiply(safeTax).divide(HUNDRED, 2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = taxableAmount.add(taxAmount);
        BigDecimal totalProfit = taxableAmount.subtract(totalCost);

        sale.setSubtotal(subtotal);
        sale.setDiscountAmount(discountAmount);
        sale.setTaxAmount(taxAmount);
        sale.setTotalAmount(totalAmount);
        sale.setTotalCost(totalCost);
        sale.setTotalProfit(totalProfit);

        return saleRepository.save(sale);
    }

    @Transactional
    public Sale returnSale(Long id) {
        Sale sale = findById(id);
        if (sale.isReturned()) {
            throw new IllegalStateException("Invoice " + sale.getInvoiceNumber() + " has already been returned.");
        }
        for (SaleItem item : sale.getItems()) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
            productRepository.save(product);
        }
        sale.setStatus("RETURNED");
        sale.setReturnedAt(LocalDateTime.now());
        return saleRepository.save(sale);
    }

    public BigDecimal getTotalRevenue() {
        return saleRepository.findAll().stream()
                .filter(s -> !s.isReturned())
                .map(Sale::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalProfit() {
        return saleRepository.findAll().stream()
                .filter(s -> !s.isReturned())
                .map(Sale::getTotalProfit)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTodayRevenue() {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1);
        return saleRepository.findBySaleDateBetweenOrderBySaleDateDesc(start, end).stream()
                .filter(s -> !s.isReturned())
                .map(Sale::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long countAll() {
        return saleRepository.count();
    }

    private BigDecimal normalizePercent(BigDecimal value, String label) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value.compareTo(BigDecimal.ZERO) < 0 || value.compareTo(HUNDRED) > 0) {
            throw new IllegalArgumentException(label + " percentage must be between 0 and 100.");
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private String generateInvoiceNumber() {
        String datePart = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        int randomPart = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "INV-" + datePart + "-" + randomPart;
    }
}
