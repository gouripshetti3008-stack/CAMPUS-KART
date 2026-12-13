package com.campuskart.service;

import com.campuskart.dto.BuyingRequestDto;
import com.campuskart.dto.CreateBuyingRequestDto;
import com.campuskart.entity.*;
import com.campuskart.exception.ApiException;
import com.campuskart.repository.BuyingRequestRepository;
import com.campuskart.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BuyingRequestService {

    private final BuyingRequestRepository buyingRequestRepository;
    private final ProductRepository productRepository;
    private final UserService userService;

    public BuyingRequestService(
        BuyingRequestRepository buyingRequestRepository,
        ProductRepository productRepository,
        UserService userService
    ) {
        this.buyingRequestRepository = buyingRequestRepository;
        this.productRepository = productRepository;
        this.userService = userService;
    }

    @Transactional
    public BuyingRequestDto sendRequest(CreateBuyingRequestDto dto, Authentication authentication) {
        Student buyer = userService.getCurrentStudent(authentication);
        Product product = productRepository.findById(dto.getProductId())
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found."));

        if (product.getSeller().getId().equals(buyer.getId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot send a buying request for your own product.");
        }

        if (product.getAvailabilityStatus() == AvailabilityStatus.SOLD) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This product has already been sold.");
        }

        boolean duplicateExists = buyingRequestRepository.existsByProductIdAndBuyerIdAndRequestStatusIn(
            product.getId(),
            buyer.getId(),
            List.of(RequestStatus.PENDING, RequestStatus.ACCEPTED)
        );
        if (duplicateExists) {
            throw new ApiException(
                HttpStatus.CONFLICT,
                "You already have an active buying request for this product."
            );
        }

        BuyingRequest request = new BuyingRequest();
        request.setProduct(product);
        request.setBuyer(buyer);
        request.setSeller(product.getSeller());
        request.setRequestStatus(RequestStatus.PENDING);
        request.setMeetupSpot(
            dto.getMeetupSpot() != null && !dto.getMeetupSpot().isBlank()
                ? dto.getMeetupSpot().trim()
                : "Central Library"
        );
        request.setMessage(
            dto.getMessage() != null && !dto.getMessage().isBlank()
                ? dto.getMessage().trim()
                : "Hi, I would like to buy \"" + product.getTitle() + "\"."
        );

        return BuyingRequestDto.fromEntity(buyingRequestRepository.save(request));
    }

    @Transactional(readOnly = true)
    public List<BuyingRequestDto> getSentRequests(Authentication authentication) {
        Student buyer = userService.getCurrentStudent(authentication);
        return buyingRequestRepository.findByBuyerIdOrderByCreatedAtDesc(buyer.getId()).stream()
            .map(BuyingRequestDto::fromEntity)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BuyingRequestDto> getReceivedRequests(Authentication authentication) {
        Student seller = userService.getCurrentStudent(authentication);
        return buyingRequestRepository.findBySellerIdOrderByCreatedAtDesc(seller.getId()).stream()
            .map(BuyingRequestDto::fromEntity)
            .toList();
    }

    @Transactional
    public BuyingRequestDto acceptRequest(Long requestId, Authentication authentication) {
        return updateSellerDecision(requestId, RequestStatus.ACCEPTED, authentication);
    }

    @Transactional
    public BuyingRequestDto rejectRequest(Long requestId, Authentication authentication) {
        return updateSellerDecision(requestId, RequestStatus.REJECTED, authentication);
    }

    @Transactional
    public void withdrawRequest(Long requestId, Authentication authentication) {
        Student buyer = userService.getCurrentStudent(authentication);
        BuyingRequest request = buyingRequestRepository.findById(requestId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Buying request not found."));

        if (!request.getBuyer().getId().equals(buyer.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only the buyer can withdraw this request.");
        }
        buyingRequestRepository.delete(request);
    }

    private BuyingRequestDto updateSellerDecision(
        Long requestId,
        RequestStatus newStatus,
        Authentication authentication
    ) {
        Student seller = userService.getCurrentStudent(authentication);
        BuyingRequest request = buyingRequestRepository.findById(requestId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Buying request not found."));

        if (!request.getSeller().getId().equals(seller.getId())) {
            throw new ApiException(
                HttpStatus.FORBIDDEN,
                "Only the product seller can accept or reject this buying request."
            );
        }

        request.setRequestStatus(newStatus);
        return BuyingRequestDto.fromEntity(buyingRequestRepository.save(request));
    }
}
