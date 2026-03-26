package com.pos.kassa.api.controller;

import com.pos.kassa.common.ApiResponse;
import com.pos.kassa.domain.dto.PageResponse;
import com.pos.kassa.domain.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Tag(name = "Customers", description = "Mijozlar API")
@SecurityRequirement(name = "bearerAuth")
public class CustomerController {

    private final CustomerService customerService;

    /**
     * Paginated mijozlar ro'yxati.
     * Ixtiyoriy: search (ism yoki telefon bo'yicha).
     */
    @GetMapping
    @Operation(summary = "Mijozlar ro'yxati (paginated, ixtiyoriy search)")
    public ResponseEntity<ApiResponse<PageResponse<CustomerService.CustomerResponse>>> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                customerService.getAll(search, PageRequest.of(page, size, Sort.by("fullName")))));
    }

    /** Paginatsiyasiz barcha aktiv mijozlar — Flutter sync uchun. */
    @GetMapping("/sync")
    @Operation(summary = "Barcha aktiv mijozlar (paginatsiyasiz, Flutter sync)")
    public ResponseEntity<ApiResponse<List<CustomerService.CustomerResponse>>> getAllForSync() {
        return ResponseEntity.ok(ApiResponse.ok(customerService.getAllList()));
    }

    /** ID bo'yicha bitta mijoz. */
    @GetMapping("/{id}")
    @Operation(summary = "ID bo'yicha mijoz")
    public ResponseEntity<ApiResponse<CustomerService.CustomerResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(customerService.getById(id)));
    }

    /** Telefon bo'yicha qidirish — Flutter kassa ekrani uchun. */
    @GetMapping("/phone/{phone}")
    @Operation(summary = "Telefon bo'yicha mijoz")
    public ResponseEntity<ApiResponse<CustomerService.CustomerResponse>> getByPhone(@PathVariable String phone) {
        return ResponseEntity.ok(ApiResponse.ok(customerService.getByPhone(phone)));
    }

    /**
     * Yangi mijoz yaratish.
     * Telefon unique — mavjud bo'lsa 409 Conflict.
     */
    @PostMapping
    @Operation(summary = "Yangi mijoz (telefon unique)")
    public ResponseEntity<ApiResponse<CustomerService.CustomerResponse>> create(
            @RequestBody CustomerService.CustomerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(customerService.create(request), "Mijoz yaratildi"));
    }

    /** Mijozni yangilash. */
    @PutMapping("/{id}")
    @Operation(summary = "Mijozni yangilash")
    public ResponseEntity<ApiResponse<CustomerService.CustomerResponse>> update(
            @PathVariable Long id,
            @RequestBody CustomerService.CustomerRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(customerService.update(id, request), "Mijoz yangilandi"));
    }

    /** Soft delete. */
    @DeleteMapping("/{id}")
    @Operation(summary = "Mijozni o'chirish (soft delete)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        customerService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Mijoz o'chirildi"));
    }

    /**
     * Bonus ball qo'shish yoki ayirish.
     * delta musbat — qo'shish, manfiy — ayirish.
     * Natija hech qachon 0 dan past bo'lmaydi.
     */
    @PatchMapping("/{id}/bonus")
    @Operation(summary = "Bonus ball qo'shish/ayirish")
    public ResponseEntity<ApiResponse<CustomerService.CustomerResponse>> updateBonus(
            @PathVariable Long id,
            @Valid @RequestBody BonusRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                customerService.updateBonus(id, request.getDelta()), "Bonus yangilandi"));
    }

    @Data
    public static class BonusRequest {
        @NotNull(message = "Delta qiymati talab qilinadi")
        private Integer delta;
    }
}
