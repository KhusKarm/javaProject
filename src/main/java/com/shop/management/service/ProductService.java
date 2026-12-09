package com.shop.management.service;

import com.shop.management.model.Product;
import com.shop.management.repository.ProductRepository;
import com.shop.management.repository.SaleRepository;
import com.shop.management.repository.StockInRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final StockInRepository stockInRepository;
    private final SaleRepository saleRepository;

    public ProductService(ProductRepository productRepository,
                          StockInRepository stockInRepository,
                          SaleRepository saleRepository) {
        this.productRepository = productRepository;
        this.stockInRepository = stockInRepository;
        this.saleRepository = saleRepository;
    }

    public List<Product> findAll(String query) {
        if (query != null && !query.isBlank()) {
            return productRepository.search(query.trim());
        }
        return productRepository.findAllByOrderByNameAsc();
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
    }

    public List<Product> findLowStockProducts() {
        return productRepository.findLowStockProducts();
    }

    @Transactional
    public Product save(Product product) {
        productRepository.findBySkuIgnoreCase(product.getSku().trim()).ifPresent(existing -> {
            if (product.getId() == null || !existing.getId().equals(product.getId())) {
                throw new IllegalArgumentException("A product with SKU '" + product.getSku() + "' already exists.");
            }
        });
        product.setSku(product.getSku().trim().toUpperCase());
        product.setName(product.getName().trim());
        product.setCategory(product.getCategory().trim());
        return productRepository.save(product);
    }

    @Transactional
    public void deleteById(Long id) {
        if (stockInRepository.existsByProductId(id) || saleRepository.existsSaleItemByProductId(id)) {
            throw new IllegalStateException("Cannot delete product because it has existing stock-in or sales history.");
        }
        productRepository.deleteById(id);
    }

    public BigDecimal getTotalInventoryCostValue() {
        return productRepository.findAll().stream()
                .map(Product::getInventoryCostValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalInventoryRetailValue() {
        return productRepository.findAll().stream()
                .map(Product::getInventoryRetailValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long countAll() {
        return productRepository.count();
    }
}
