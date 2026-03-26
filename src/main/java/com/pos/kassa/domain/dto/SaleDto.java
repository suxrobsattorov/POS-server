package com.pos.kassa.domain.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class SaleDto {

    @Data
    public static class CreateRequest {
        private Long customerId;
        private BigDecimal discountAmount = BigDecimal.ZERO;
        private String terminalId;
        private String note;
        private Long shiftId;

        @NotEmpty(message = "Kamida bitta mahsulot kerak")
        @Valid
        private List<ItemRequest> items;

        @NotEmpty(message = "Kamida bitta to'lov usuli kerak")
        @Valid
        private List<PaymentRequest> payments;
    }

    @Data
    public static class ItemRequest {
        @NotNull
        private Long productId;
        @NotNull @DecimalMin("0.001")
        private BigDecimal quantity;
        private BigDecimal price;
        private BigDecimal discountPercent = BigDecimal.ZERO;
    }

    @Data
    public static class PaymentRequest {
        @NotNull
        private Long paymentMethodId;
        @NotNull @DecimalMin("0.01")
        private BigDecimal amount;
        private String referenceNumber;
    }

    @Data
    public static class VoidRequest {
        private String reason;
    }

    /** Flutter offline sync — bir nechta sotuv paketini yuborish. */
    @Data
    public static class BatchSyncRequest {
        @NotEmpty(message = "Kamida bitta sotuv kerak")
        @Valid
        private List<SyncItem> sales;
    }

    /** Bitta offline sotuv ma'lumoti. */
    @Data
    public static class SyncItem extends CreateRequest {
        /** Flutter-dagi mahalliy id — javobda moslashtirish uchun qaytariladi. */
        private String offlineId;
        /** Sotilib bo'lingan vaqt (offline). */
        private LocalDateTime createdAt;
    }

    @Builder @Data
    public static class BatchSyncResponse {
        private int synced;
        private int failed;
        private List<SyncResult> results;
    }

    @Builder @Data
    public static class SyncResult {
        private String offlineId;
        private boolean success;
        private Long saleId;
        private String saleNumber;
        private String error;
    }

    @Builder @Data
    public static class Response {
        private Long id;
        private String saleNumber;
        private String cashierName;
        private String customerName;
        private BigDecimal totalAmount;
        private BigDecimal discountAmount;
        private BigDecimal taxAmount;
        private BigDecimal netAmount;
        /** Barcha to'lovlar summasi. */
        private BigDecimal paidAmount;
        /** Qaytim (paidAmount - netAmount, minimum 0). */
        private BigDecimal changeAmount;
        private String status;
        private String terminalId;
        private List<ItemResponse> items;
        private List<PaymentResponse> payments;
        private LocalDateTime createdAt;
    }

    @Builder @Data
    public static class ItemResponse {
        private Long id;
        private Long productId;
        private String productName;
        private String barcode;
        private BigDecimal quantity;
        private BigDecimal unitPrice;
        private BigDecimal discountPercent;
        private BigDecimal subtotal;
    }

    @Builder @Data
    public static class PaymentResponse {
        private Long id;
        private String paymentMethodName;
        private BigDecimal amount;
        private String referenceNumber;
        private String status;
    }
}
