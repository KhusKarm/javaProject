package com.shop.management.controller;

import com.shop.management.model.Product;
import com.shop.management.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public String listProducts(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("activePage", "products");
        model.addAttribute("products", productService.findAll(q));
        model.addAttribute("q", q);
        model.addAttribute("totalCostValue", productService.getTotalInventoryCostValue());
        model.addAttribute("totalRetailValue", productService.getTotalInventoryRetailValue());
        return "products/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("activePage", "products");
        model.addAttribute("product", new Product());
        model.addAttribute("isEdit", false);
        return "products/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("activePage", "products");
            model.addAttribute("product", productService.findById(id));
            model.addAttribute("isEdit", true);
            return "products/form";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/products";
        }
    }

    @PostMapping("/save")
    public String saveProduct(@Valid @ModelAttribute("product") Product product,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("activePage", "products");
            model.addAttribute("isEdit", product.getId() != null);
            return "products/form";
        }

        try {
            productService.save(product);
            redirectAttributes.addFlashAttribute("successMessage", "Product saved successfully.");
            return "redirect:/products";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("activePage", "products");
            model.addAttribute("isEdit", product.getId() != null);
            model.addAttribute("errorMessage", ex.getMessage());
            return "products/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Product deleted.");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/products";
    }
}
