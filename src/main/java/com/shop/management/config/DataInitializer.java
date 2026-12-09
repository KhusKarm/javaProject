package com.shop.management.config;

import com.shop.management.model.AppUser;
import com.shop.management.model.Product;
import com.shop.management.model.Supplier;
import com.shop.management.repository.AppUserRepository;
import com.shop.management.repository.ProductRepository;
import com.shop.management.repository.SupplierRepository;
import com.shop.management.service.SaleService;
import com.shop.management.service.StockInService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final AppUserRepository appUserRepository;
    private final SupplierRepository supplierRepository;
    private final PasswordEncoder passwordEncoder;
    private final StockInService stockInService;
    private final SaleService saleService;

    public DataInitializer(ProductRepository productRepository,
                           AppUserRepository appUserRepository,
                           SupplierRepository supplierRepository,
                           PasswordEncoder passwordEncoder,
                           StockInService stockInService,
                           SaleService saleService) {
        this.productRepository = productRepository;
        this.appUserRepository = appUserRepository;
        this.supplierRepository = supplierRepository;
        this.passwordEncoder = passwordEncoder;
        this.stockInService = stockInService;
        this.saleService = saleService;
    }

    @Override
    public void run(String... args) {
        if (appUserRepository.count() == 0) {
            createUser("admin", "admin123", "Shop Admin", "ADMIN");
            createUser("cashier", "cashier123", "Counter Cashier", "CASHIER");
        }

        if (supplierRepository.count() == 0) {
            createSupplier("TechDistributors Ltd", "+1-555-0142", "orders@techdist.example", "42 Market Street", "Electronics supplier");
            createSupplier("PaperCo Wholesale", "+1-555-0198", "sales@paperco.example", "18 Industrial Ave", "Stationery & office supplies");
        }

        if (productRepository.count() > 0) {
            return;
        }

        Product p1 = createProduct("ELEC-101", "Wireless Optical Mouse", "Electronics", "8.50", "15.00", 20, 5);
        Product p2 = createProduct("ELEC-102", "USB-C Fast Charger 20W", "Electronics", "6.00", "12.50", 12, 5);
        Product p3 = createProduct("STAT-201", "A4 Spiral Notebook (200p)", "Stationery", "1.80", "3.50", 40, 10);
        Product p4 = createProduct("STAT-202", "Gel Pen Pack (10 pcs)", "Stationery", "2.20", "4.50", 4, 8);
        Product p5 = createProduct("GROC-301", "Arabica Coffee Beans 500g", "Groceries", "7.00", "12.00", 15, 5);

        stockInService.recordStockIn(p1.getId(), 10, new BigDecimal("8.50"), "TechDistributors Ltd", "Initial restock", false);
        stockInService.recordStockIn(p3.getId(), 20, new BigDecimal("1.80"), "PaperCo Wholesale", "Bulk stationery batch", false);

        saleService.createSale(
                "Aarav Sharma",
                new BigDecimal("5.00"),
                new BigDecimal("10.00"),
                List.of(p1.getId(), p3.getId()),
                List.of(2, 5)
        );
    }

    private Product createProduct(String sku, String name, String category,
                                  String cost, String selling, int stock, int minStock) {
        Product p = new Product();
        p.setSku(sku);
        p.setName(name);
        p.setCategory(category);
        p.setCostPrice(new BigDecimal(cost));
        p.setSellingPrice(new BigDecimal(selling));
        p.setStockQuantity(stock);
        p.setMinStockLevel(minStock);
        return productRepository.save(p);
    }

    private void createUser(String username, String rawPassword, String fullName, String role) {
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setFullName(fullName);
        user.setRole(role);
        user.setEnabled(true);
        appUserRepository.save(user);
    }

    private void createSupplier(String name, String phone, String email, String address, String notes) {
        Supplier s = new Supplier();
        s.setName(name);
        s.setPhone(phone);
        s.setEmail(email);
        s.setAddress(address);
        s.setNotes(notes);
        supplierRepository.save(s);
    }
}
