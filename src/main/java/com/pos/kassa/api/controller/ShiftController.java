package com.pos.kassa.api.controller;

import com.pos.kassa.common.ApiResponse;
import com.pos.kassa.domain.dto.PageResponse;
import com.pos.kassa.domain.dto.ShiftDto;
import com.pos.kassa.domain.service.ShiftService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/shifts")
@RequiredArgsConstructor
@Tag(name = "Shifts", description = "Smena boshqaruvi API")
@SecurityRequirement(name = "bearerAuth")
public class ShiftController {

    private final ShiftService shiftService;

    /** Yangi smena ochish. */
    @PostMapping("/open")
    @Operation(summary = "Smena ochish")
    public ResponseEntity<ApiResponse<ShiftDto.Response>> openShift(
            @Valid @RequestBody ShiftDto.OpenRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(shiftService.openShift(request), "Smena ochildi"));
    }

    /**
     * Smenani yopish — joriy foydalanuvchining ochiq smenasi.
     * Eski path: /shifts/close — orqaga mos kelish uchun saqlanmoqda.
     */
    @PostMapping("/close")
    @Operation(summary = "Joriy smenani yopish (eski path)")
    public ResponseEntity<ApiResponse<ShiftDto.Response>> closeShiftLegacy(
            @Valid @RequestBody ShiftDto.CloseRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(shiftService.closeShift(null, request), "Smena yopildi"));
    }

    /**
     * Smenani ID bo'yicha yopish.
     * Path: /shifts/{id}/close
     */
    @PostMapping("/{id}/close")
    @Operation(summary = "ID bo'yicha smenani yopish")
    public ResponseEntity<ApiResponse<ShiftDto.Response>> closeShiftById(
            @PathVariable Long id,
            @Valid @RequestBody ShiftDto.CloseRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(shiftService.closeShift(id, request), "Smena yopildi"));
    }

    /** Joriy foydalanuvchining ochiq smenasi. Ochiq smena bo'lmasa null qaytadi. */
    @GetMapping("/current")
    @Operation(summary = "Joriy ochiq smena (yo'q bo'lsa null)")
    public ResponseEntity<ApiResponse<ShiftDto.Response>> getCurrentShift() {
        ShiftDto.Response shift = shiftService.getCurrentShift();
        return ResponseEntity.ok(ApiResponse.ok(shift));
    }

    /** Smena tarixi — paginated. */
    @GetMapping
    @Operation(summary = "Smena tarixi (paginated)")
    public ResponseEntity<ApiResponse<PageResponse<ShiftDto.Response>>> getHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                shiftService.getHistory(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "openedAt")))));
    }

    /** Smena tarixi — eski path /history saqlanmoqda. */
    @GetMapping("/history")
    @Operation(summary = "Smena tarixi (eski path)")
    public ResponseEntity<ApiResponse<PageResponse<ShiftDto.Response>>> getHistoryLegacy(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                shiftService.getHistory(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "openedAt")))));
    }
}
