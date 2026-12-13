package com.campuskart.controller;

import com.campuskart.dto.ProductDto;
import com.campuskart.dto.ProductRequest;
import com.campuskart.entity.AvailabilityStatus;
import com.campuskart.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductDto> createProductMultipart(
        @Valid @ModelAttribute ProductRequest request,
        @RequestParam(value = "image", required = false) MultipartFile image,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(productService.createProduct(request, image, authentication));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProductDto> createProductJson(
        @Valid @RequestBody ProductRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(productService.createProduct(request, null, authentication));
    }

    @GetMapping
    public ResponseEntity<List<ProductDto>> getAllProducts(
        @RequestParam(required = false) String q,
        @RequestParam(required = false) String category,
        @RequestParam(required = false) BigDecimal minPrice,
        @RequestParam(required = false) BigDecimal maxPrice,
        @RequestParam(required = false) String condition,
        @RequestParam(required = false) Boolean availableOnly,
        @RequestParam(required = false) AvailabilityStatus availabilityStatus,
        @RequestParam(required = false) String sort,
        @RequestParam(required = false) Integer limit
    ) {
        return ResponseEntity.ok(
            productService.searchProducts(
                q, category, minPrice, maxPrice, condition, availableOnly, availabilityStatus, sort, limit
            )
        );
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductDto>> searchProducts(
        @RequestParam(required = false) String q,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String category,
        @RequestParam(required = false) BigDecimal minPrice,
        @RequestParam(required = false) BigDecimal maxPrice,
        @RequestParam(required = false) String condition,
        @RequestParam(required = false) Boolean availableOnly,
        @RequestParam(required = false) AvailabilityStatus availabilityStatus,
        @RequestParam(required = false) String sort,
        @RequestParam(required = false) Integer limit
    ) {
        String effectiveQuery = (q != null && !q.isBlank()) ? q : keyword;
        return ResponseEntity.ok(
            productService.searchProducts(
                effectiveQuery, category, minPrice, maxPrice, condition, availableOnly, availabilityStatus, sort, limit
            )
        );
    }

    @GetMapping("/my")
    public ResponseEntity<List<ProductDto>> getMyProducts(Authentication authentication) {
        return ResponseEntity.ok(productService.getMyProducts(authentication));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProductDto> updateProductJson(
        @PathVariable Long id,
        @Valid @RequestBody ProductRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.ok(productService.updateProduct(id, request, null, false, authentication));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductDto> updateProductMultipart(
        @PathVariable Long id,
        @Valid @ModelAttribute ProductRequest request,
        @RequestParam(value = "image", required = false) MultipartFile image,
        @RequestParam(value = "removeImage", defaultValue = "false") boolean removeImage,
        Authentication authentication
    ) {
        return ResponseEntity.ok(productService.updateProduct(id, request, image, removeImage, authentication));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteProduct(
        @PathVariable Long id,
        Authentication authentication
    ) {
        productService.deleteProduct(id, authentication);
        return ResponseEntity.ok(Map.of("message", "Product deleted successfully."));
    }
}
