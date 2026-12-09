package com.shop.management.controller;

import com.shop.management.model.Sale;
import com.shop.management.service.PdfInvoiceService;
import com.shop.management.service.ProductService;
import com.shop.management.service.SaleService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/sales")
public class SaleController {

    private final SaleService saleService;
    private final ProductService productService;
    private final PdfInvoiceService pdfInvoiceService;

    public SaleController(SaleService saleService,
                          ProductService productService,
                          PdfInvoiceService pdfInvoiceService) {
        this.saleService = saleService;
        this.productService = productService;
        this.pdfInvoiceService = pdfInvoiceService;
    }

    @GetMapping
    public String listSales(Model model) {
        model.addAttribute("activePage", "sales");
        model.addAttribute("sales", saleService.findAll());
        model.addAttribute("totalRevenue", saleService.getTotalRevenue());
        model.addAttribute("totalProfit", saleService.getTotalProfit());
        return "sales/list";
    }

    @GetMapping("/new")
    public String showNewSaleForm(Model model) {
        model.addAttribute("activePage", "new-sale");
        model.addAttribute("products", productService.findAll(null));
        return "sales/new";
    }

    @PostMapping("/create")
    public String createSale(@RequestParam(required = false) String customerName,
                             @RequestParam(defaultValue = "0") BigDecimal discountPercent,
                             @RequestParam(defaultValue = "0") BigDecimal taxPercent,
                             @RequestParam(value = "productId", required = false) List<Long> productIds,
                             @RequestParam(value = "quantity", required = false) List<Integer> quantities,
                             RedirectAttributes redirectAttributes) {
        try {
            Sale saved = saleService.createSale(customerName, discountPercent, taxPercent, productIds, quantities);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Sale recorded! Invoice " + saved.getInvoiceNumber() + " generated.");
            return "redirect:/sales/" + saved.getId();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/sales/new";
        }
    }

    @GetMapping("/{id}")
    public String viewInvoice(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("activePage", "sales");
            model.addAttribute("sale", saleService.findById(id));
            return "sales/invoice";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/sales";
        }
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadInvoicePdf(@PathVariable Long id) {
        Sale sale = saleService.findById(id);
        byte[] pdfBytes = pdfInvoiceService.generateInvoicePdf(sale);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + sale.getInvoiceNumber() + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @PostMapping("/{id}/return")
    public String returnSale(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Sale returned = saleService.returnSale(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Invoice " + returned.getInvoiceNumber() + " marked as RETURNED and stock restored.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/sales/" + id;
    }
}
