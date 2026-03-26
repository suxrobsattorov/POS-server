package com.pos.kassa.api.controller;

import com.pos.kassa.common.ApiResponse;
import com.pos.kassa.domain.service.CategoryService;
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
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "Kategoriyalar API")
@SecurityRequirement(name = "bearerAuth")
public class CategoryController {

    private final CategoryService categoryService;

    /** Barcha aktiv kategoriyalar sort_order bo'yicha. */
    @GetMapping
    @Operation(summary = "Barcha kategoriyalar (sort_order bo'yicha)")
    public ResponseEntity<ApiResponse<List<CategoryService.CategoryResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(categoryService.getAll()));
    }

    /** Daraxt ko'rinishida — ota va bolalar bilan. */
    @GetMapping("/tree")
    @Operation(summary = "Kategoriyalar daraxti (parent + children)")
    public ResponseEntity<ApiResponse<List<CategoryService.CategoryResponse>>> getTree() {
        return ResponseEntity.ok(ApiResponse.ok(categoryService.getTree()));
    }

    /** Yangi kategoriya yaratish — faqat ADMIN. */
    @PostMapping
    @Operation(summary = "Yangi kategoriya")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<CategoryService.CategoryResponse>> create(
            @RequestBody CategoryService.CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(categoryService.create(request), "Kategoriya yaratildi"));
    }

    /** Kategoriyani yangilash. */
    @PutMapping("/{id}")
    @Operation(summary = "Kategoriyani yangilash")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<CategoryService.CategoryResponse>> update(
            @PathVariable Long id,
            @RequestBody CategoryService.CategoryRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(categoryService.update(id, request), "Kategoriya yangilandi"));
    }

    /**
     * Kategoriyani o'chirish.
     * Agar faol mahsulotlar bo'lsa — 409 Conflict.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Kategoriyani o'chirish (faol mahsulot bo'lsa 409)")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Kategoriya o'chirildi"));
    }

    /** Kategoriya faolligini almashtirish. */
    @PatchMapping("/{id}/toggle")
    @Operation(summary = "Kategoriya aktiv/nofaol")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<CategoryService.CategoryResponse>> toggle(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(categoryService.toggle(id)));
    }
}
