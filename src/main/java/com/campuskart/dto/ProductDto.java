package com.campuskart.dto;

import com.campuskart.entity.AvailabilityStatus;
import com.campuskart.entity.Product;
import com.campuskart.entity.Student;

import java.math.BigDecimal;
import java.time.Instant;

public class ProductDto {

    private Long id;
    private String title;
    private String name;
    private String category;
    private String description;
    private BigDecimal price;
    private BigDecimal retailPrice;
    private String condition;
    private String imageUrl;
    private AvailabilityStatus availabilityStatus;
    private String status;
    private boolean featured;
    private boolean recommended;
    private Long sellerId;
    private String sellerName;
    private String sellerYear;
    private String sellerPhone;
    private String location;
    private Instant createdAt;

    public static ProductDto fromEntity(Product product) {
        ProductDto dto = new ProductDto();
        Student seller = product.getSeller();
        dto.id = product.getId();
        dto.title = product.getTitle();
        dto.name = product.getTitle();
        dto.category = product.getCategory();
        dto.description = product.getDescription();
        dto.price = product.getPrice();
        dto.retailPrice = product.getRetailPrice();
        dto.condition = product.getCondition();
        dto.imageUrl = product.getImageUrl(); // null when no image uploaded
        dto.availabilityStatus = product.getAvailabilityStatus();
        dto.status = product.getAvailabilityStatus() == AvailabilityStatus.SOLD ? "Sold" : "Available";
        dto.featured = product.isFeatured();
        dto.recommended = product.isRecommended();
        dto.sellerId = seller.getId();
        dto.sellerName = seller.getFullName();
        dto.sellerYear = seller.getDepartment() != null && !seller.getDepartment().isBlank()
            ? seller.getDepartment()
            : seller.getCollegeName();
        dto.sellerPhone = seller.getPhoneNumber();
        dto.location = seller.getCampusArea() != null && !seller.getCampusArea().isBlank()
            ? seller.getCampusArea()
            : seller.getCollegeName();
        dto.createdAt = product.getCreatedAt();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BigDecimal getRetailPrice() {
        return retailPrice;
    }

    public String getCondition() {
        return condition;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public AvailabilityStatus getAvailabilityStatus() {
        return availabilityStatus;
    }

    public String getStatus() {
        return status;
    }

    public boolean isFeatured() {
        return featured;
    }

    public boolean isRecommended() {
        return recommended;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public String getSellerName() {
        return sellerName;
    }

    public String getSellerYear() {
        return sellerYear;
    }

    public String getSellerPhone() {
        return sellerPhone;
    }

    public String getLocation() {
        return location;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
