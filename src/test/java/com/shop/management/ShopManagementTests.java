package com.shop.management;

import com.shop.management.model.Product;
import com.shop.management.model.Sale;
import com.shop.management.model.Supplier;
import com.shop.management.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ShopManagementTests {

    @Autowired
    private ProductService productService;

    @Autowired
    private StockInService stockInService;

    @Autowired
    private SaleService saleService;

    @Autowired
    private PdfInvoiceService pdfInvoiceService;

    @Autowired
    private ReportService reportService;

    @Autowired
    private SupplierService supplierService;

    @Autowired
    private UserService userService;

    @Test
    void stockInAndSaleCalculationsWorkCorrectly() {
        Product p = new Product();
        p.setSku("TEST-900");
        p.setName("Test Item");
        p.setCategory("Test");
        p.setCostPrice(new BigDecimal("10.00"));
        p.setSellingPrice(new BigDecimal("20.00"));
        p.setStockQuantity(5);
        p.setMinStockLevel(2);
        Product saved = productService.save(p);

        // Add 5 units via StockIn -> stock becomes 10
        var stockIn = stockInService.recordStockIn(
                saved.getId(), 5, new BigDecimal("10.00"), "Test Supplier", "Batch 1", false);
        assertEquals(new BigDecimal("50.00"), stockIn.getTotalCost());
        assertEquals(10, productService.findById(saved.getId()).getStockQuantity());

        // Sell 3 units with 10% discount and 5% tax
        // Subtotal = 60.00, Discount = 6.00, Taxable = 54.00, Tax = 2.70, Total = 56.70
        // Cost = 30.00, Profit = 54.00 - 30.00 = 24.00
        Sale sale = saleService.createSale(
                "Test Buyer",
                new BigDecimal("10.00"),
                new BigDecimal("5.00"),
                List.of(saved.getId()),
                List.of(3)
        );

        assertEquals(new BigDecimal("60.00"), sale.getSubtotal());
        assertEquals(new BigDecimal("6.00"), sale.getDiscountAmount());
        assertEquals(new BigDecimal("2.70"), sale.getTaxAmount());
        assertEquals(new BigDecimal("56.70"), sale.getTotalAmount());
        assertEquals(new BigDecimal("24.00"), sale.getTotalProfit());
        assertEquals(7, productService.findById(saved.getId()).getStockQuantity());
    }

    @Test
    void sellingMoreThanAvailableStockThrowsException() {
        Product p = new Product();
        p.setSku("TEST-901");
        p.setName("Limited Item");
        p.setCategory("Test");
        p.setCostPrice(new BigDecimal("5.00"));
        p.setSellingPrice(new BigDecimal("10.00"));
        p.setStockQuantity(2);
        p.setMinStockLevel(1);
        Product saved = productService.save(p);

        assertThrows(IllegalStateException.class, () ->
                saleService.createSale("Buyer", BigDecimal.ZERO, BigDecimal.ZERO,
                        List.of(saved.getId()), List.of(5)));
    }

    @Test
    void returnSalePdfReportSupplierAndUserWork() {
        Product p = new Product();
        p.setSku("TEST-902");
        p.setName("Returnable Item");
        p.setCategory("Test");
        p.setCostPrice(new BigDecimal("10.00"));
        p.setSellingPrice(new BigDecimal("15.00"));
        p.setStockQuantity(10);
        p.setMinStockLevel(2);
        Product saved = productService.save(p);

        Sale sale = saleService.createSale("Walk-in", BigDecimal.ZERO, BigDecimal.ZERO,
                List.of(saved.getId()), List.of(4));
        assertEquals(6, productService.findById(saved.getId()).getStockQuantity());

        byte[] pdf = pdfInvoiceService.generateInvoicePdf(sale);
        assertTrue(pdf.length > 100);
        assertEquals('%', (char) pdf[0]);
        assertEquals('P', (char) pdf[1]);

        Sale returned = saleService.returnSale(sale.getId());
        assertTrue(returned.isReturned());
        assertEquals(10, productService.findById(saved.getId()).getStockQuantity());

        var report = reportService.generateReport(null, null);
        assertNotNull(reportService.toCsv(report));

        Supplier sup = new Supplier();
        sup.setName("Unit Test Supplier");
        assertNotNull(supplierService.save(sup).getId());

        var user = userService.createUser("cashier2", "pass1234", "Second Cashier", "CASHIER");
        assertEquals("CASHIER", user.getRole());
    }
}
