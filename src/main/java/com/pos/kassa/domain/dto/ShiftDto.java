package com.pos.kassa.domain.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ShiftDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OpenRequest {
        @NotNull(message = "Boshlang'ich summa kiritilishi shart")
        @DecimalMin(value = "0", message = "Summa 0 dan kam bo'lmasligi kerak")
        private BigDecimal openAmount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CloseRequest {
        @NotNull(message = "Yakuniy summa kiritilishi shart")
        @DecimalMin(value = "0", message = "Summa 0 dan kam bo'lmasligi kerak")
        private BigDecimal closeAmount;

        private String notes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private Long cashierId;
        private String cashierName;
        private String status;
        private BigDecimal openAmount;
        private BigDecimal closeAmount;
        private BigDecimal totalSales;
        private BigDecimal totalCash;
        private LocalDateTime openedAt;
        private LocalDateTime closedAt;
        private int salesCount;
    }
}
