package com.shop.management.controller;

import com.shop.management.service.ProductService;
import com.shop.management.service.StockInService;
import com.shop.management.service.SupplierService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/stock-in")
public class StockInController {

    private final StockInService stockInService;
    private final ProductService productService;
    private final SupplierService supplierService;

    public StockInController(StockInService stockInService,
                             ProductService productService,
                             SupplierService supplierService) {
        this.stockInService = stockInService;
        this.productService = productService;
        this.supplierService = supplierService;
    }

    @GetMapping
    public String listStockIn(Model model) {
        model.addAttribute("activePage", "stock-in");
        model.addAttribute("products", productService.findAll(null));
        model.addAttribute("suppliers", supplierService.findAll());
        model.addAttribute("stockIns", stockInService.findAll());
        model.addAttribute("totalPurchaseSpend", stockInService.getTotalPurchaseSpend());
        return "stock-in/list";
    }

    @PostMapping("/add")
    public String recordStockIn(@RequestParam Long productId,
                                @RequestParam Integer quantityAdded,
                                @RequestParam BigDecimal unitCost,
                                @RequestParam String supplierName,
                                @RequestParam(required = false) String notes,
                                @RequestParam(defaultValue = "false") boolean updateProductCost,
                                RedirectAttributes redirectAttributes) {
        try {
            stockInService.recordStockIn(productId, quantityAdded, unitCost, supplierName, notes, updateProductCost);
            redirectAttributes.addFlashAttribute("successMessage", "Incoming stock recorded and inventory updated.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/stock-in";
    }
}
