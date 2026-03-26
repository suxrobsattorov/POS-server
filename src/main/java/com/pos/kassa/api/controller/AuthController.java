package com.pos.kassa.api.controller;

import com.pos.kassa.common.ApiResponse;
import com.pos.kassa.domain.dto.AuthDto;
import com.pos.kassa.domain.dto.UserDto;
import com.pos.kassa.domain.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Autentifikatsiya API")
public class AuthController {

    private final AuthService authService;

    /** Username + parol bilan login. */
    @PostMapping("/login")
    @Operation(summary = "Login (username + parol)")
    public ResponseEntity<ApiResponse<AuthDto.AuthResponse>> login(
            @Valid @RequestBody AuthDto.LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(authService.login(request)));
    }

    /**
     * PIN bilan login — Flutter kassa ekrani uchun.
     * Path: /api/v1/auth/login/pin
     */
    @PostMapping("/login/pin")
    @Operation(summary = "PIN bilan login")
    public ResponseEntity<ApiResponse<AuthDto.AuthResponse>> pinLoginByPath(
            @Valid @RequestBody AuthDto.PinLoginRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(authService.pinLogin(request)));
    }

    /**
     * PIN bilan login — orqaga mos kelishi uchun qoldirilgan eski endpoint.
     * Path: /api/v1/auth/pin-login
     */
    @PostMapping("/pin-login")
    @Operation(summary = "PIN bilan login (eski path — deprecated)")
    public ResponseEntity<ApiResponse<AuthDto.AuthResponse>> pinLogin(
            @Valid @RequestBody AuthDto.PinLoginRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(authService.pinLogin(request)));
    }

    /** Refresh token bilan yangi access token olish. */
    @PostMapping("/refresh")
    @Operation(summary = "Token yangilash")
    public ResponseEntity<ApiResponse<AuthDto.AuthResponse>> refresh(
            @Valid @RequestBody AuthDto.RefreshRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(authService.refresh(request)));
    }

    /** Token-ni blacklist-ga qo'shib chiqish. */
    @PostMapping("/logout")
    @Operation(summary = "Chiqish")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
            authService.logout(authHeader.substring(7));
        }
        return ResponseEntity.ok(ApiResponse.ok("Tizimdan chiqildi"));
    }

    /** Joriy foydalanuvchi ma'lumotlari (Bearer token talab qilinadi). */
    @GetMapping("/me")
    @Operation(summary = "Joriy foydalanuvchi", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<UserDto.Response>> me() {
        return ResponseEntity.ok(ApiResponse.ok(authService.getCurrentUser()));
    }
}
