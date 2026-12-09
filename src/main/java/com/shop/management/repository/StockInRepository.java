package com.shop.management.repository;

import com.shop.management.model.StockIn;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockInRepository extends JpaRepository<StockIn, Long> {
    List<StockIn> findAllByOrderByReceivedAtDesc();
    boolean existsByProductId(Long productId);
}
