package com.campuskart.service;

import com.campuskart.dto.ProductDto;
import com.campuskart.dto.ProductRequest;
import com.campuskart.entity.AvailabilityStatus;
import com.campuskart.entity.Product;
import com.campuskart.entity.Student;
import com.campuskart.exception.ApiException;
import com.campuskart.repository.ProductRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class ProductService {

    private static final Set<String> VALID_CATEGORIES = Set.of(
        "Books", "Electronics", "Calculators", "Stationery", "Others"
    );

    private final ProductRepository productRepository;
    private final UserService userService;
    private final FileStorageService fileStorageService;

    public ProductService(
        ProductRepository productRepository,
        UserService userService,
        FileStorageService fileStorageService
    ) {
        this.productRepository = productRepository;
        this.userService = userService;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public ProductDto createProduct(
        ProductRequest request,
        MultipartFile image,
        Authentication authentication
    ) {
        Student seller = userService.getCurrentStudent(authentication);
        String category = normalizeCategory(request.getCategory());
        String imageUrl = fileStorageService.storeOptionalProductImage(image); // null when no image uploaded

        Product product = new Product();
        product.setTitle(request.getTitle().trim());
        product.setCategory(category);
        product.setDescription(request.getDescription().trim());
        product.setPrice(request.getPrice());
        product.setRetailPrice(request.getPrice().multiply(BigDecimal.valueOf(2.2)));
        product.setCondition(request.getCondition().trim());
        product.setImageUrl(imageUrl);
        product.setSeller(seller);
        product.setAvailabilityStatus(AvailabilityStatus.AVAILABLE);
        product.setFeatured(false);
        product.setRecommended(true);

        return ProductDto.fromEntity(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public List<ProductDto> searchProducts(
        String query,
        String category,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        String condition,
        Boolean availableOnly,
        AvailabilityStatus availabilityStatus,
        String sortParam,
        Integer limit
    ) {
        Specification<Product> spec = (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (query != null && !query.isBlank()) {
                String pattern = "%" + query.trim().toLowerCase() + "%";
                predicates.add(
                    cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern),
                        cb.like(cb.lower(root.get("category")), pattern)
                    )
                );
            }

            if (category != null && !category.isBlank() && !"All".equalsIgnoreCase(category.trim())) {
                predicates.add(cb.equal(cb.lower(root.get("category")), category.trim().toLowerCase()));
            }

            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }

            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }

            if (condition != null && !condition.isBlank() && !"All".equalsIgnoreCase(condition.trim())) {
                predicates.add(cb.equal(cb.lower(root.get("condition")), condition.trim().toLowerCase()));
            }

            if (Boolean.TRUE.equals(availableOnly)) {
                predicates.add(cb.equal(root.get("availabilityStatus"), AvailabilityStatus.AVAILABLE));
            } else if (availabilityStatus != null) {
                predicates.add(cb.equal(root.get("availabilityStatus"), availabilityStatus));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Sort sort = resolveSort(sortParam);
        List<ProductDto> results = productRepository.findAll(spec, sort).stream()
            .map(ProductDto::fromEntity)
            .toList();

        if (limit != null && limit > 0 && results.size() > limit) {
            return results.subList(0, limit);
        }
        return results;
    }

    @Transactional(readOnly = true)
    public ProductDto getProductById(Long id) {
        Product product = findOwnedOrAnyProduct(id);
        return ProductDto.fromEntity(product);
    }

    @Transactional(readOnly = true)
    public List<ProductDto> getMyProducts(Authentication authentication) {
        Student current = userService.getCurrentStudent(authentication);
        return productRepository.findBySellerIdOrderByCreatedAtDesc(current.getId()).stream()
            .map(ProductDto::fromEntity)
            .toList();
    }

    @Transactional
    public ProductDto updateProduct(
        Long id,
        ProductRequest request,
        MultipartFile image,
        boolean removeImage,
        Authentication authentication
    ) {
        Student current = userService.getCurrentStudent(authentication);
        Product product = findOwnedOrAnyProduct(id);
        assertOwner(product, current);

        product.setTitle(request.getTitle().trim());
        product.setCategory(normalizeCategory(request.getCategory()));
        product.setDescription(request.getDescription().trim());
        product.setPrice(request.getPrice());
        product.setCondition(request.getCondition().trim());
        if (request.getAvailabilityStatus() != null) {
            product.setAvailabilityStatus(request.getAvailabilityStatus());
        }

        if (removeImage) {
            product.setImageUrl(null);
        } else if (image != null && !image.isEmpty()) {
            product.setImageUrl(fileStorageService.storeOptionalProductImage(image));
        }

        return ProductDto.fromEntity(productRepository.save(product));
    }

    @Transactional
    public void deleteProduct(Long id, Authentication authentication) {
        Student current = userService.getCurrentStudent(authentication);
        Product product = findOwnedOrAnyProduct(id);
        assertOwner(product, current);
        productRepository.delete(product);
    }

    private Product findOwnedOrAnyProduct(Long id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found."));
    }

    private void assertOwner(Product product, Student current) {
        if (!product.getSeller().getId().equals(current.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only the product owner can modify or delete this listing.");
        }
    }

    private String normalizeCategory(String category) {
        String trimmed = category != null ? category.trim() : "";
        return VALID_CATEGORIES.stream()
            .filter(valid -> valid.equalsIgnoreCase(trimmed))
            .findFirst()
            .orElseThrow(() -> new ApiException(
                HttpStatus.BAD_REQUEST,
                "Invalid category. Choose Books, Electronics, Calculators, Stationery, or Others."
            ));
    }

    private Sort resolveSort(String sortParam) {
        if (sortParam == null) {
            return Sort.by(Sort.Direction.DESC, "featured", "createdAt");
        }
        return switch (sortParam.toLowerCase()) {
            case "price_asc", "price-asc" -> Sort.by(Sort.Direction.ASC, "price");
            case "price_desc", "price-desc" -> Sort.by(Sort.Direction.DESC, "price");
            case "newest", "recent" -> Sort.by(Sort.Direction.DESC, "createdAt");
            default -> Sort.by(Sort.Direction.DESC, "featured").and(Sort.by(Sort.Direction.DESC, "createdAt"));
        };
    }
}
