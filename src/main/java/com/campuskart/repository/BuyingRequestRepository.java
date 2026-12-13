package com.campuskart.repository;

import com.campuskart.entity.BuyingRequest;
import com.campuskart.entity.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface BuyingRequestRepository extends JpaRepository<BuyingRequest, Long> {
    List<BuyingRequest> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);
    List<BuyingRequest> findBySellerIdOrderByCreatedAtDesc(Long sellerId);
    boolean existsByProductIdAndBuyerIdAndRequestStatusIn(
        Long productId,
        Long buyerId,
        Collection<RequestStatus> statuses
    );
}
