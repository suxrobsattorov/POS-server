package com.pos.kassa.api.controller;

import com.pos.kassa.common.ApiResponse;
import com.pos.kassa.domain.service.StockMovementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * Stock harakatlari (kirim/chiqim) boshqaruvi.
 *
 * <p>GET  /api/v1/stock-movements?productId=&page=0&size=20  — harakat tarixi
 * <p>POST /api/v1/stock-movements                             — qo'lda kirim/chiqim
 */
@RestController
@RequestMapping("/api/v1/stock-movements")
@RequiredArgsConstructor
@Tag(name = "Stock Movements", description = "Ombor harakatlari API")
@SecurityRequirement(name = "bearerAuth")
public class StockMovementController {

    private final StockMovementService stockMovementService;

    /**
     * Paginated stock harakatlari tarixi.
     * productId berilsa — faqat shu mahsulot bo'yicha, aks holda barchasi.
     */
    @GetMapping
    @Operation(summary = "Stock harakatlari tarixi (paginated, productId ixtiyoriy)")
    public ResponseEntity<ApiResponse<Page<StockMovementService.MovementResponse>>> getAll(
            @RequestParam(required = false) Long productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                stockMovementService.getAll(
                        productId,
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))));
    }

    /**
     * Qo'lda stock harakati yaratish.
     * type: IN (kirim), OUT (chiqim), ADJUSTMENT (tuzatish — to'g'ridan-to'g'ri qiymat),
     *        INVENTORY (inventarizatsiya).
     * MANAGER va undan yuqori rol talab qilinadi.
     */
    @PostMapping
    @Operation(summary = "Qo'lda stock harakati (IN | OUT | ADJUSTMENT | INVENTORY)")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<StockMovementService.MovementResponse>> create(
            @Valid @RequestBody CreateRequest request) {
        StockMovementService.MovementRequest serviceRequest = StockMovementService.MovementRequest.builder()
                .productId(request.getProductId())
                .type(request.getType())
                .quantity(request.getQuantity())
                .note(request.getNote())
                .build();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(stockMovementService.create(serviceRequest), "Harakat saqlandi"));
    }

    // -------------------------------------------------------------------------
    // Request DTO (validation annotatsiyalari bilan)
    // -------------------------------------------------------------------------

    @Data
    public static class CreateRequest {

        @NotNull(message = "Mahsulot ID talab qilinadi")
        private Long productId;

        /**
         * Harakat turi.
         * Qabul qilinadigan: IN, OUT, ADJUSTMENT, INVENTORY.
         */
        @NotBlank(message = "Tur talab qilinadi: IN | OUT | ADJUSTMENT | INVENTORY")
        private String type;

        @NotNull(message = "Miqdor talab qilinadi")
        @DecimalMin(value = "0.001", message = "Miqdor 0 dan katta bo'lishi kerak")
        private BigDecimal quantity;

        private String note;
    }
}
