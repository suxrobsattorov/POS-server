package com.pos.kassa.api.controller;

import com.pos.kassa.common.ApiResponse;
import com.pos.kassa.domain.service.PaymentMethodService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payment-methods")
@RequiredArgsConstructor
@Tag(name = "Payment Methods", description = "To'lov usullari API")
@SecurityRequirement(name = "bearerAuth")
public class PaymentMethodController {

    private final PaymentMethodService service;

    /** Barcha to'lov usullari (aktiv va nofaol). */
    @GetMapping
    @Operation(summary = "Barcha to'lov usullari")
    public ResponseEntity<ApiResponse<List<PaymentMethodService.PaymentMethodResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(service.getAll()));
    }

    /** Faqat aktiv to'lov usullari — Flutter sync uchun. */
    @GetMapping("/active")
    @Operation(summary = "Faqat aktiv to'lov usullari (Flutter sync)")
    public ResponseEntity<ApiResponse<List<PaymentMethodService.PaymentMethodResponse>>> getActive() {
        return ResponseEntity.ok(ApiResponse.ok(service.getActive()));
    }

    /** @deprecated — /active ga o'ting. */
    @GetMapping("/sync")
    @Operation(summary = "Aktiv to'lov usullari (deprecated, /active ishlating)")
    public ResponseEntity<ApiResponse<List<PaymentMethodService.PaymentMethodResponse>>> getActiveLegacy() {
        return ResponseEntity.ok(ApiResponse.ok(service.getActive()));
    }

    /** Yangi to'lov usuli yaratish. Faqat ADMIN. */
    @PostMapping
    @Operation(summary = "Yangi to'lov usuli")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<PaymentMethodService.PaymentMethodResponse>> create(
            @RequestBody PaymentMethodService.PaymentMethodRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(service.create(request), "To'lov usuli yaratildi"));
    }

    /** To'lov usulini yangilash. Faqat ADMIN. */
    @PutMapping("/{id}")
    @Operation(summary = "To'lov usulini yangilash")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<PaymentMethodService.PaymentMethodResponse>> update(
            @PathVariable Long id,
            @RequestBody PaymentMethodService.PaymentMethodRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(service.update(id, request), "To'lov usuli yangilandi"));
    }

    /** Aktiv/nofaol almashtirish. Faqat ADMIN. */
    @PatchMapping("/{id}/toggle")
    @Operation(summary = "To'lov usuli aktiv/nofaol")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<PaymentMethodService.PaymentMethodResponse>> toggle(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(service.toggle(id)));
    }

    /**
     * To'lov usulini o'chirish.
     * Agar sotuvlarda ishlatilgan bo'lsa — 409 Conflict.
     * Faqat ADMIN.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "To'lov usulini o'chirish (sotuvda ishlatilgan bo'lsa 409)")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("To'lov usuli o'chirildi"));
    }
}
