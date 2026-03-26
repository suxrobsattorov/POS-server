package com.pos.kassa.api.controller;

import com.pos.kassa.common.ApiResponse;
import com.pos.kassa.domain.dto.PageResponse;
import com.pos.kassa.domain.dto.SaleDto;
import com.pos.kassa.domain.service.SaleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/sales")
@RequiredArgsConstructor
@Tag(name = "Sales", description = "Sotuvlar API")
@SecurityRequirement(name = "bearerAuth")
public class SaleController {

    private final SaleService saleService;

    /** Yangi sotuv yaratish — atomik: stock, sale_items, payments, shift stats bir transaksiyada. */
    @PostMapping
    @Operation(summary = "Yangi sotuv yaratish (atomic)")
    public ResponseEntity<ApiResponse<SaleDto.Response>> create(
            @Valid @RequestBody SaleDto.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(saleService.createSale(request), "Sotuv yaratildi"));
    }

    /**
     * Paginated sotuvlar ro'yxati.
     * Filter: from, to, cashierId, customerId, status.
     */
    @GetMapping
    @Operation(summary = "Sotuvlar ro'yxati (paginated)")
    public ResponseEntity<ApiResponse<PageResponse<SaleDto.Response>>> getAll(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) Long cashierId,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                saleService.getAll(from, to, cashierId, customerId, status,
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))));
    }

    /** Bitta sotuv detali — items va payments bilan. */
    @GetMapping("/{id}")
    @Operation(summary = "Sotuv detali (items va payments bilan)")
    public ResponseEntity<ApiResponse<SaleDto.Response>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(saleService.getById(id)));
    }

    /**
     * Sotuvni bekor qilish (void) — faqat MANAGER va undan yuqori.
     * Stock qaytariladi, status=VOIDED.
     */
    @PostMapping("/{id}/void")
    @Operation(summary = "Sotuvni bekor qilish (MANAGER+)")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<SaleDto.Response>> voidSale(
            @PathVariable Long id,
            @RequestBody(required = false) SaleDto.VoidRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                saleService.voidSale(id, request != null ? request.getReason() : null),
                "Sotuv bekor qilindi"));
    }

    /**
     * Flutter offline sinxronizatsiya — bir nechta sotuvni bir vaqtda saqlash.
     * Har bir sotuv alohida transaksiyada: xato bo'lsa faqat shu sotuv failed bo'ladi.
     */
    @PostMapping("/batch-sync")
    @Operation(summary = "Flutter offline sync — bir nechta sotuv")
    public ResponseEntity<ApiResponse<SaleDto.BatchSyncResponse>> batchSync(
            @Valid @RequestBody SaleDto.BatchSyncRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(saleService.batchSync(request), "Sinxronizatsiya bajarildi"));
    }
}
