package com.shop.management.controller;

import com.shop.management.service.ProductService;
import com.shop.management.service.SaleService;
import com.shop.management.service.StockInService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final ProductService productService;
    private final SaleService saleService;
    private final StockInService stockInService;

    public DashboardController(ProductService productService,
                               SaleService saleService,
                               StockInService stockInService) {
        this.productService = productService;
        this.saleService = saleService;
        this.stockInService = stockInService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        var lowStockProducts = productService.findLowStockProducts();
        model.addAttribute("activePage", "dashboard");
        model.addAttribute("totalProducts", productService.countAll());
        model.addAttribute("lowStockCount", lowStockProducts.size());
        model.addAttribute("lowStockProducts", lowStockProducts);
        model.addAttribute("inventoryCostValue", productService.getTotalInventoryCostValue());
        model.addAttribute("inventoryRetailValue", productService.getTotalInventoryRetailValue());
        model.addAttribute("totalRevenue", saleService.getTotalRevenue());
        model.addAttribute("totalProfit", saleService.getTotalProfit());
        model.addAttribute("todayRevenue", saleService.getTodayRevenue());
        model.addAttribute("totalPurchases", stockInService.getTotalPurchaseSpend());
        model.addAttribute("recentSales", saleService.findRecent());
        return "dashboard";
    }
}
