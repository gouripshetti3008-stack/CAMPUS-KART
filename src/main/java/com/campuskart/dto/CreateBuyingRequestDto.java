package com.campuskart.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateBuyingRequestDto {

    @NotNull(message = "Product ID is required.")
    private Long productId;

    @Size(max = 500, message = "Message cannot exceed 500 characters.")
    private String message;

    @Size(max = 160, message = "Meetup spot cannot exceed 160 characters.")
    private String meetupSpot;

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getMeetupSpot() {
        return meetupSpot;
    }

    public void setMeetupSpot(String meetupSpot) {
        this.meetupSpot = meetupSpot;
    }
}
