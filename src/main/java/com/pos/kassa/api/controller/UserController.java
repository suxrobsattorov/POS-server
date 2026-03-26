package com.pos.kassa.api.controller;

import com.pos.kassa.common.ApiResponse;
import com.pos.kassa.domain.dto.PageResponse;
import com.pos.kassa.domain.dto.UserDto;
import com.pos.kassa.domain.service.UserService;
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
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Foydalanuvchilarni boshqarish API")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    /**
     * Paginated foydalanuvchilar ro'yxati.
     * Filter: role, search (ism yoki username).
     * Faqat ADMIN va SUPER_ADMIN uchun.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Barcha foydalanuvchilar (paginated, filter: role, search)")
    public ResponseEntity<ApiResponse<PageResponse<UserDto.Response>>> getAll(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                userService.getAll(role, search, PageRequest.of(page, size, Sort.by("id")))));
    }

    /**
     * Paginatsiyasiz sodda ro'yxat — id, username, fullName, role.
     * Flutter PIN-login ekrani uchun.
     * Barcha autentifikatsiya qilingan foydalanuvchilar uchun.
     */
    @GetMapping("/list")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "PIN login uchun foydalanuvchilar ro'yxati (id, fullName, role)")
    public ResponseEntity<ApiResponse<List<UserDto.SimpleInfo>>> getSimpleList() {
        return ResponseEntity.ok(ApiResponse.ok(userService.getSimpleList()));
    }

    /** ID bo'yicha bitta foydalanuvchi. Faqat ADMIN. */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "ID bo'yicha foydalanuvchi")
    public ResponseEntity<ApiResponse<UserDto.Response>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(userService.getById(id)));
    }

    /**
     * Yangi foydalanuvchi yaratish.
     * PIN ko'rsatilmasa — avtomatik 4 ta raqamli PIN generatsiya qilinadi.
     * Faqat ADMIN.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Yangi foydalanuvchi (PIN avtomatik generatsiya)")
    public ResponseEntity<ApiResponse<UserDto.Response>> create(
            @Valid @RequestBody UserDto.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(userService.create(request), "Foydalanuvchi yaratildi"));
    }

    /** Foydalanuvchini yangilash. Faqat ADMIN. */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Foydalanuvchini yangilash")
    public ResponseEntity<ApiResponse<UserDto.Response>> update(
            @PathVariable Long id,
            @Valid @RequestBody UserDto.UpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(userService.update(id, request), "Foydalanuvchi yangilandi"));
    }

    /**
     * Soft delete — isActive = false.
     * O'zi o'chirishga harakat → 400.
     * Faqat ADMIN.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Foydalanuvchini o'chirish (soft delete, o'zi o'chirolmaydi)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Foydalanuvchi o'chirildi"));
    }

    /** isActive flagini almashtirish. Faqat ADMIN. */
    @PatchMapping("/{id}/toggle")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Foydalanuvchi faolligini o'zgartirish (toggle)")
    public ResponseEntity<ApiResponse<UserDto.Response>> toggleActive(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(userService.toggleActive(id)));
    }

    /** PIN kodni o'zgartirish. Faqat ADMIN. */
    @PatchMapping("/{id}/pin")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "PIN kodni o'zgartirish")
    public ResponseEntity<ApiResponse<Void>> updatePin(
            @PathVariable Long id,
            @Valid @RequestBody UserDto.PinUpdateRequest request) {
        userService.updatePin(id, request.getPin());
        return ResponseEntity.ok(ApiResponse.ok("PIN o'zgartirildi"));
    }
}
