package com.campuskart.repository;

import com.campuskart.entity.AvailabilityStatus;
import com.campuskart.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    List<Product> findBySellerIdOrderByCreatedAtDesc(Long sellerId);
    List<Product> findByAvailabilityStatusOrderByCreatedAtDesc(AvailabilityStatus status);
}
