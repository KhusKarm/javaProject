package com.shop.management.service;

import com.shop.management.model.Supplier;
import com.shop.management.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierService(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    public List<Supplier> findAll() {
        return supplierRepository.findAllByOrderByNameAsc();
    }

    public Supplier findById(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Supplier not found: " + id));
    }

    @Transactional
    public Supplier save(Supplier supplier) {
        String cleanName = supplier.getName().trim();
        supplierRepository.findByNameIgnoreCase(cleanName).ifPresent(existing -> {
            if (supplier.getId() == null || !existing.getId().equals(supplier.getId())) {
                throw new IllegalArgumentException("Supplier '" + cleanName + "' already exists.");
            }
        });
        supplier.setName(cleanName);
        if (supplier.getEmail() != null && supplier.getEmail().isBlank()) {
            supplier.setEmail(null);
        }
        return supplierRepository.save(supplier);
    }

    @Transactional
    public void deleteById(Long id) {
        supplierRepository.deleteById(id);
    }
}
