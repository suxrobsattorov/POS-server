package com.pos.kassa.domain.service;

import com.pos.kassa.domain.entity.Product;
import com.pos.kassa.domain.entity.StockMovement;
import com.pos.kassa.domain.entity.User;
import com.pos.kassa.domain.repository.ProductRepository;
import com.pos.kassa.domain.repository.StockMovementRepository;
import com.pos.kassa.domain.repository.UserRepository;
import com.pos.kassa.exception.BusinessException;
import com.pos.kassa.exception.ResourceNotFoundException;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Stock harakatlari (kirim/chiqim/tuzatish) bilan ishlash.
 * Har bir operatsiya atomik: product.stockQuantity va stock_movements bir transaksiyada.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StockMovementService {

    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    /**
     * Paginated stock harakatlari tarixi.
     * productId null bo'lsa — barcha mahsulotlar bo'yicha.
     */
    @Transactional(readOnly = true)
    public Page<MovementResponse> getAll(Long productId, Pageable pageable) {
        Page<StockMovement> page;
        if (productId != null) {
            page = stockMovementRepository.findByProductIdOrderByCreatedAtDesc(productId, pageable);
        } else {
            page = stockMovementRepository.findAll(pageable);
        }
        return page.map(this::toResponse);
    }

    /**
     * Qo'lda stock harakati yaratish (kirim/chiqim/tuzatish).
     * type: IN — kirim, OUT — chiqim, ADJUSTMENT — tuzatish (to'g'ridan-to'g'ri qiymat).
     */
    @Transactional
    public MovementResponse create(MovementRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Mahsulot", request.getProductId()));

        BigDecimal beforeQty = product.getStockQuantity();
        BigDecimal changeQty = request.getQuantity();
        BigDecimal afterQty;
        StockMovement.MovementType movementType;

        switch (request.getType().toUpperCase()) {
            case "IN" -> {
                afterQty = beforeQty.add(changeQty);
                movementType = StockMovement.MovementType.IN;
            }
            case "OUT" -> {
                afterQty = beforeQty.subtract(changeQty);
                if (afterQty.compareTo(BigDecimal.ZERO) < 0) {
                    throw new BusinessException(
                            "Stock yetarli emas. Mavjud: " + beforeQty + ", so'ralgan: " + changeQty);
                }
                movementType = StockMovement.MovementType.OUT;
            }
            case "ADJUSTMENT" -> {
                afterQty = changeQty;
                movementType = StockMovement.MovementType.ADJUSTMENT;
            }
            case "INVENTORY" -> {
                afterQty = changeQty;
                movementType = StockMovement.MovementType.INVENTORY;
            }
            default -> throw new BusinessException(
                    "Noto'g'ri tur: " + request.getType() +
                    ". Qabul qilinadigan: IN, OUT, ADJUSTMENT, INVENTORY");
        }

        product.setStockQuantity(afterQty);
        productRepository.save(product);

        User currentUser = getCurrentUser();
        StockMovement movement = StockMovement.builder()
                .product(product)
                .type(movementType)
                .quantity(changeQty)
                .beforeQty(beforeQty)
                .afterQty(afterQty)
                .referenceType("MANUAL")
                .note(request.getNote())
                .createdBy(currentUser)
                .build();

        StockMovement saved = stockMovementRepository.save(movement);
        log.info("Stock movement created: productId={}, type={}, before={}, after={}, by={}",
                product.getId(), movementType, beforeQty, afterQty,
                currentUser != null ? currentUser.getUsername() : "unknown");

        return toResponse(saved);
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username).orElse(null);
    }

    private MovementResponse toResponse(StockMovement m) {
        return MovementResponse.builder()
                .id(m.getId())
                .productId(m.getProduct().getId())
                .productName(m.getProduct().getName())
                .type(m.getType().name())
                .quantity(m.getQuantity())
                .beforeQty(m.getBeforeQty())
                .afterQty(m.getAfterQty())
                .referenceId(m.getReferenceId())
                .referenceType(m.getReferenceType())
                .note(m.getNote())
                .createdBy(m.getCreatedBy() != null ? m.getCreatedBy().getFullName() : null)
                .createdAt(m.getCreatedAt())
                .build();
    }

    // -------------------------------------------------------------------------
    // Inner DTOs
    // -------------------------------------------------------------------------

    @Data @Builder
    public static class MovementRequest {
        private Long productId;
        /** Qabul qilinadigan: IN, OUT, ADJUSTMENT, INVENTORY */
        private String type;
        private BigDecimal quantity;
        private String note;
    }

    @Data @Builder
    public static class MovementResponse {
        private Long id;
        private Long productId;
        private String productName;
        private String type;
        private BigDecimal quantity;
        private BigDecimal beforeQty;
        private BigDecimal afterQty;
        private Long referenceId;
        private String referenceType;
        private String note;
        private String createdBy;
        private LocalDateTime createdAt;
    }
}
