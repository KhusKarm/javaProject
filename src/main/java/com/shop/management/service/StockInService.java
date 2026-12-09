package com.shop.management.service;

import com.shop.management.model.Product;
import com.shop.management.model.StockIn;
import com.shop.management.repository.ProductRepository;
import com.shop.management.repository.StockInRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class StockInService {

    private final StockInRepository stockInRepository;
    private final ProductRepository productRepository;

    public StockInService(StockInRepository stockInRepository, ProductRepository productRepository) {
        this.stockInRepository = stockInRepository;
        this.productRepository = productRepository;
    }

    public List<StockIn> findAll() {
        return stockInRepository.findAllByOrderByReceivedAtDesc();
    }

    @Transactional
    public StockIn recordStockIn(Long productId, Integer quantityAdded, BigDecimal unitCost,
                                 String supplierName, String notes, boolean updateProductCost) {
        if (quantityAdded == null || quantityAdded < 1) {
            throw new IllegalArgumentException("Quantity added must be at least 1.");
        }
        if (unitCost == null || unitCost.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Unit cost cannot be negative.");
        }
        if (supplierName == null || supplierName.isBlank()) {
            throw new IllegalArgumentException("Supplier name is required.");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Selected product was not found."));

        product.setStockQuantity(product.getStockQuantity() + quantityAdded);
        if (updateProductCost) {
            product.setCostPrice(unitCost);
        }
        productRepository.save(product);

        StockIn stockIn = new StockIn();
        stockIn.setProduct(product);
        stockIn.setQuantityAdded(quantityAdded);
        stockIn.setUnitCost(unitCost);
        stockIn.setTotalCost(unitCost.multiply(BigDecimal.valueOf(quantityAdded)));
        stockIn.setSupplierName(supplierName.trim());
        stockIn.setNotes(notes != null ? notes.trim() : null);
        stockIn.setReceivedAt(LocalDateTime.now());

        return stockInRepository.save(stockIn);
    }

    public BigDecimal getTotalPurchaseSpend() {
        return stockInRepository.findAll().stream()
                .map(StockIn::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
