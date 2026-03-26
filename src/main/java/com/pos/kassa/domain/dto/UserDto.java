package com.pos.kassa.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

public class UserDto {

    @Data
    public static class CreateRequest {

        @NotBlank(message = "Username majburiy")
        @Size(min = 3, max = 50, message = "Username 3-50 ta belgidan iborat bo'lishi kerak")
        private String username;

        @NotBlank(message = "Parol majburiy")
        @Size(min = 4, message = "Parol kamida 4 ta belgidan iborat bo'lishi kerak")
        private String password;

        private String fullName;

        /**
         * Ixtiyoriy. Default: CASHIER.
         * Qabul qilinadigan: SUPER_ADMIN, ADMIN, MANAGER, CASHIER.
         */
        private String role;

        /**
         * Ixtiyoriy 4 ta raqamli PIN.
         * Ko'rsatilmasa avtomatik generatsiya qilinadi.
         */
        @Size(min = 4, max = 4, message = "PIN 4 ta raqamdan iborat bo'lishi kerak")
        private String pin;
    }

    @Data
    public static class UpdateRequest {

        private String fullName;

        @Size(min = 4, message = "Parol kamida 4 ta belgidan iborat bo'lishi kerak")
        private String password;

        /** Ixtiyoriy. Qabul qilinadigan: SUPER_ADMIN, ADMIN, MANAGER, CASHIER. */
        private String role;

        /** Ixtiyoriy 4 ta raqamli PIN. */
        @Size(min = 4, max = 4, message = "PIN 4 ta raqamdan iborat bo'lishi kerak")
        private String pin;

        private Boolean active;
    }

    @Data
    public static class PinUpdateRequest {

        @NotBlank(message = "PIN talab qilinadi")
        @Size(min = 4, max = 4, message = "PIN 4 ta raqamdan iborat bo'lishi kerak")
        private String pin;
    }

    @Builder
    @Data
    public static class Response {
        private Long id;
        private String username;
        private String fullName;
        private String role;
        private Boolean isActive;
        private Boolean hasPin;
        /** Faqat yaratish javobida — PIN avtomatik generatsiya qilingan bo'lsa. */
        private String generatedPin;
        /** Admin panel uchun — ochiq PIN. */
        private String pinCodePlain;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Builder
    @Data
    public static class SimpleInfo {
        private Long id;
        private String username;
        private String fullName;
        private String role;
    }
}
