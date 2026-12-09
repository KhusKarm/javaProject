package com.shop.management.controller;

import com.shop.management.model.Supplier;
import com.shop.management.service.SupplierService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/suppliers")
public class SupplierController {

    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    @GetMapping
    public String listSuppliers(Model model) {
        model.addAttribute("activePage", "suppliers");
        model.addAttribute("suppliers", supplierService.findAll());
        model.addAttribute("supplier", new Supplier());
        return "suppliers/list";
    }

    @PostMapping("/save")
    public String saveSupplier(@Valid @ModelAttribute("supplier") Supplier supplier,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("activePage", "suppliers");
            model.addAttribute("suppliers", supplierService.findAll());
            return "suppliers/list";
        }
        try {
            supplierService.save(supplier);
            redirectAttributes.addFlashAttribute("successMessage", "Supplier saved successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/suppliers";
    }

    @PostMapping("/{id}/delete")
    public String deleteSupplier(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        supplierService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Supplier deleted.");
        return "redirect:/suppliers";
    }
}
