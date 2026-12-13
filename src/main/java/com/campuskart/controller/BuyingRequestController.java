package com.campuskart.controller;

import com.campuskart.dto.BuyingRequestDto;
import com.campuskart.dto.CreateBuyingRequestDto;
import com.campuskart.service.BuyingRequestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/requests")
public class BuyingRequestController {

    private final BuyingRequestService buyingRequestService;

    public BuyingRequestController(BuyingRequestService buyingRequestService) {
        this.buyingRequestService = buyingRequestService;
    }

    @PostMapping
    public ResponseEntity<BuyingRequestDto> sendRequest(
        @Valid @RequestBody CreateBuyingRequestDto dto,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(buyingRequestService.sendRequest(dto, authentication));
    }

    @GetMapping("/sent")
    public ResponseEntity<List<BuyingRequestDto>> getSentRequests(Authentication authentication) {
        return ResponseEntity.ok(buyingRequestService.getSentRequests(authentication));
    }

    @GetMapping("/received")
    public ResponseEntity<List<BuyingRequestDto>> getReceivedRequests(Authentication authentication) {
        return ResponseEntity.ok(buyingRequestService.getReceivedRequests(authentication));
    }

    @PutMapping("/{id}/accept")
    public ResponseEntity<BuyingRequestDto> acceptRequest(
        @PathVariable Long id,
        Authentication authentication
    ) {
        return ResponseEntity.ok(buyingRequestService.acceptRequest(id, authentication));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<BuyingRequestDto> rejectRequest(
        @PathVariable Long id,
        Authentication authentication
    ) {
        return ResponseEntity.ok(buyingRequestService.rejectRequest(id, authentication));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> withdrawRequest(
        @PathVariable Long id,
        Authentication authentication
    ) {
        buyingRequestService.withdrawRequest(id, authentication);
        return ResponseEntity.ok(Map.of("message", "Buying request withdrawn."));
    }
}
