package com.pos.kassa.api.controller;

import com.pos.kassa.common.ApiResponse;
import com.pos.kassa.domain.dto.PageResponse;
import com.pos.kassa.domain.dto.ProductDto;
import com.pos.kassa.domain.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Mahsulotlar API")
@SecurityRequirement(name = "bearerAuth")
public class ProductController {

    private final ProductService productService;

    /**
     * Paginated mahsulotlar ro'yxati.
     * Filter: search, categoryId, lowStock, isActive.
     */
    @GetMapping
    @Operation(summary = "Barcha mahsulotlar (paginated)")
    public ResponseEntity<ApiResponse<PageResponse<ProductDto.Response>>> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Boolean lowStock,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                productService.getAll(search, categoryId, lowStock, isActive,
                        PageRequest.of(page, size, Sort.by("name")))));
    }

    /** Paginatsiyasiz barcha aktiv mahsulotlar — Flutter offline sync uchun. */
    @GetMapping("/all-active")
    @Operation(summary = "Barcha aktiv mahsulotlar (paginatsiyasiz, Flutter sync uchun)")
    public ResponseEntity<ApiResponse<List<ProductDto.Response>>> getAllActive() {
        return ResponseEntity.ok(ApiResponse.ok(productService.getAllForSync()));
    }

    /** @deprecated — /all-active ga o'ting. Eski Flutter versiyalari bilan mos kelish uchun saqlanmoqda. */
    @GetMapping("/sync")
    @Operation(summary = "Offline sync uchun barcha mahsulotlar (deprecated, /all-active ishlating)")
    public ResponseEntity<ApiResponse<List<ProductDto.Response>>> getAllForSync() {
        return ResponseEntity.ok(ApiResponse.ok(productService.getAllForSync()));
    }

    /** Mahsulot qidirish (ism yoki barcode bo'yicha). */
    @GetMapping("/search")
    @Operation(summary = "Mahsulot qidirish")
    public ResponseEntity<ApiResponse<List<ProductDto.Response>>> search(@RequestParam String q) {
        return ResponseEntity.ok(ApiResponse.ok(productService.search(q)));
    }

    /** Kam qolgan mahsulotlar ro'yxati. */
    @GetMapping("/low-stock")
    @Operation(summary = "Kam stock mahsulotlar")
    public ResponseEntity<ApiResponse<List<ProductDto.Response>>> getLowStock() {
        return ResponseEntity.ok(ApiResponse.ok(productService.getLowStock()));
    }

    /** ID bo'yicha bitta mahsulot. */
    @GetMapping("/{id}")
    @Operation(summary = "ID bo'yicha mahsulot")
    public ResponseEntity<ApiResponse<ProductDto.Response>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(productService.getById(id)));
    }

    /** Barcode bo'yicha mahsulot qidirish (kassa ekrani uchun). */
    @GetMapping("/barcode/{code}")
    @Operation(summary = "Barcode bo'yicha mahsulot")
    public ResponseEntity<ApiResponse<ProductDto.Response>> getByBarcode(@PathVariable String code) {
        return ResponseEntity.ok(ApiResponse.ok(productService.getByBarcode(code)));
    }

    /** Yangi mahsulot yaratish — faqat ADMIN/MANAGER. */
    @PostMapping
    @Operation(summary = "Yangi mahsulot yaratish")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ProductDto.Response>> create(
            @Valid @RequestBody ProductDto.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(productService.create(request), "Mahsulot yaratildi"));
    }

    /** Mahsulot ma'lumotlarini yangilash — faqat ADMIN/MANAGER. */
    @PutMapping("/{id}")
    @Operation(summary = "Mahsulotni yangilash")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ProductDto.Response>> update(
            @PathVariable Long id,
            @Valid @RequestBody ProductDto.UpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(productService.update(id, request), "Mahsulot yangilandi"));
    }

    /** Mahsulotni o'chirish (soft delete: isActive=false) — faqat ADMIN. */
    @DeleteMapping("/{id}")
    @Operation(summary = "Mahsulotni o'chirish (soft delete)")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Mahsulot o'chirildi"));
    }

    /**
     * Stock miqdorini o'zgartirish.
     * type: ADD | SUBTRACT | SET
     */
    @PatchMapping("/{id}/stock")
    @Operation(summary = "Stock o'zgartirish (ADD | SUBTRACT | SET)")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ProductDto.Response>> updateStock(
            @PathVariable Long id,
            @Valid @RequestBody ProductDto.StockUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(productService.updateStock(id, request), "Stock yangilandi"));
    }
}
