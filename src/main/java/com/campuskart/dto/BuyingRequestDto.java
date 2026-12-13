package com.campuskart.dto;

import com.campuskart.entity.BuyingRequest;
import com.campuskart.entity.RequestStatus;

import java.math.BigDecimal;
import java.time.Instant;

public class BuyingRequestDto {

    private Long id;
    private Long productId;
    private String productName;
    private BigDecimal productPrice;
    private String productImageUrl;
    private Long buyerId;
    private String buyerName;
    private String buyerStudentId;
    private Long sellerId;
    private String sellerName;
    private RequestStatus requestStatus;
    private String status;
    private String message;
    private String meetupSpot;
    private Instant createdAt;

    public static BuyingRequestDto fromEntity(BuyingRequest req) {
        BuyingRequestDto dto = new BuyingRequestDto();
        dto.id = req.getId();
        dto.productId = req.getProduct().getId();
        dto.productName = req.getProduct().getTitle();
        dto.productPrice = req.getProduct().getPrice();
        dto.productImageUrl = req.getProduct().getImageUrl();
        dto.buyerId = req.getBuyer().getId();
        dto.buyerName = req.getBuyer().getFullName();
        dto.buyerStudentId = req.getBuyer().getStudentId();
        dto.sellerId = req.getSeller().getId();
        dto.sellerName = req.getSeller().getFullName();
        dto.requestStatus = req.getRequestStatus();
        dto.status = formatStatus(req.getRequestStatus());
        dto.message = req.getMessage();
        dto.meetupSpot = req.getMeetupSpot();
        dto.createdAt = req.getCreatedAt();
        return dto;
    }

    private static String formatStatus(RequestStatus status) {
        return switch (status) {
            case PENDING -> "Pending";
            case ACCEPTED -> "Accepted";
            case REJECTED -> "Rejected";
        };
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public BigDecimal getProductPrice() {
        return productPrice;
    }

    public String getProductImageUrl() {
        return productImageUrl;
    }

    public Long getBuyerId() {
        return buyerId;
    }

    public String getBuyerName() {
        return buyerName;
    }

    public String getBuyerStudentId() {
        return buyerStudentId;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public String getSellerName() {
        return sellerName;
    }

    public RequestStatus getRequestStatus() {
        return requestStatus;
    }

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public String getMeetupSpot() {
        return meetupSpot;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
