package com.campuskart.dto;

import com.campuskart.entity.AvailabilityStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class ProductRequest {

    @NotBlank(message = "Product name is required.")
    @Size(min = 3, max = 150, message = "Product name must be between 3 and 150 characters.")
    private String title;

    @NotBlank(message = "Product category is required.")
    private String category;

    @NotBlank(message = "Product description is required.")
    @Size(min = 10, max = 3000, message = "Description must be between 10 and 3000 characters.")
    private String description;

    @NotNull(message = "Product price is required.")
    @DecimalMin(value = "1.00", message = "Product price must be at least ₹1.")
    private BigDecimal price;

    @NotBlank(message = "Product condition is required.")
    private String condition;

    private AvailabilityStatus availabilityStatus;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public AvailabilityStatus getAvailabilityStatus() {
        return availabilityStatus;
    }

    public void setAvailabilityStatus(AvailabilityStatus availabilityStatus) {
        this.availabilityStatus = availabilityStatus;
    }
}
