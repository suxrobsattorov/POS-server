package com.pos.kassa.api.controller;

import com.pos.kassa.common.ApiResponse;
import com.pos.kassa.domain.service.SettingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/settings")
@RequiredArgsConstructor
@Tag(name = "Settings", description = "Sozlamalar API")
@SecurityRequirement(name = "bearerAuth")
public class SettingController {

    private final SettingService settingService;

    /** Barcha sozlamalar key-value map ko'rinishida. */
    @GetMapping
    @Operation(summary = "Barcha sozlamalar (key-value map)")
    public ResponseEntity<ApiResponse<Map<String, String>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(settingService.getAllAsMap()));
    }

    /** Bitta sozlama key bo'yicha. */
    @GetMapping("/{key}")
    @Operation(summary = "Bitta sozlama")
    public ResponseEntity<ApiResponse<Map<String, String>>> getOne(@PathVariable String key) {
        return ResponseEntity.ok(ApiResponse.ok(Map.of(key, settingService.getValueOrDefault(key, ""))));
    }

    /**
     * Ko'plab sozlamalarni bir vaqtda saqlash (bulk upsert).
     * Request: [{"key": "shop.name", "value": "Do'kon"}, ...]
     */
    @PostMapping("/bulk")
    @Operation(summary = "Ko'plab sozlamalarni saqlash (bulk)")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> saveBulk(@RequestBody List<SettingEntry> entries) {
        Map<String, String> map = entries.stream()
                .collect(Collectors.toMap(SettingEntry::getKey, e -> e.getValue() != null ? e.getValue() : ""));
        settingService.updateBulk(map);
        return ResponseEntity.ok(ApiResponse.ok("Sozlamalar saqlandi"));
    }

    /** Bir nechta sozlamani map ko'rinishida saqlash. */
    @PutMapping
    @Operation(summary = "Sozlamalarni map ko'rinishida yangilash")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> updateBulkMap(@RequestBody Map<String, String> settings) {
        settingService.updateBulk(settings);
        return ResponseEntity.ok(ApiResponse.ok("Sozlamalar yangilandi"));
    }

    /** Bitta sozlamani yangilash. */
    @PutMapping("/{key}")
    @Operation(summary = "Bitta sozlamani yangilash")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> updateOne(
            @PathVariable String key,
            @RequestBody Map<String, String> body) {
        settingService.update(key, body.get("value"));
        return ResponseEntity.ok(ApiResponse.ok("Sozlama yangilandi"));
    }

    @Data
    public static class SettingEntry {
        private String key;
        private String value;
    }
}
