package com.pos.kassa.domain.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ProductDto {

    @Data
    public static class CreateRequest {
        @NotBlank(message = "Mahsulot nomi talab qilinadi")
        private String name;
        private String barcode;
        private Long categoryId;
        private String unit = "piece";
        private BigDecimal buyPrice = BigDecimal.ZERO;
        @NotNull @DecimalMin("0")
        private BigDecimal sellPrice;
        private BigDecimal stockQuantity = BigDecimal.ZERO;
        private BigDecimal minStock = BigDecimal.ZERO;
        private String imageUrl;
        private String description;
        private Boolean isActive = true;
    }

    @Data
    public static class UpdateRequest extends CreateRequest {}

    /**
     * Stock o'zgartirish so'rovi.
     * type: ADD (qo'shish), SUBTRACT (ayirish), SET (to'g'ridan-to'g'ri o'rnatish)
     */
    @Data
    public static class StockUpdateRequest {
        @NotNull(message = "Miqdor talab qilinadi")
        @DecimalMin(value = "0", message = "Miqdor 0 dan kam bo'lmasligi kerak")
        private BigDecimal quantity;

        @NotBlank(message = "Tur talab qilinadi (ADD | SUBTRACT | SET)")
        private String type; // ADD | SUBTRACT | SET

        private String reason;
    }

    @Builder @Data
    public static class Response {
        private Long id;
        private String name;
        private String barcode;
        private Long categoryId;
        private String categoryName;
        private String unit;
        private BigDecimal buyPrice;
        private BigDecimal sellPrice;
        private BigDecimal stockQuantity;
        private BigDecimal minStock;
        private String imageUrl;
        private String description;
        private Boolean isActive;
        private Boolean isLowStock;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
