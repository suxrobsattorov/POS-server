package com.pos.kassa.api.controller;

import com.pos.kassa.common.ApiResponse;
import com.pos.kassa.domain.repository.CustomerRepository;
import com.pos.kassa.domain.repository.ProductRepository;
import com.pos.kassa.domain.repository.SaleRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@Tag(name = "Reports", description = "Hisobotlar API")
@SecurityRequirement(name = "bearerAuth")
public class ReportController {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;

    /** Dashboard statistikasi — bugun va kecha, ombor holati. */
    @GetMapping("/dashboard")
    @Operation(summary = "Dashboard statistikasi")
    public ResponseEntity<ApiResponse<DashboardStats>> getDashboard() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().plusDays(1).atStartOfDay();
        LocalDateTime yesterdayStart = LocalDate.now().minusDays(1).atStartOfDay();

        BigDecimal todayRevenue = saleRepository.sumNetAmountByDateRange(todayStart, todayEnd);
        Long todaySales = saleRepository.countByDateRange(todayStart, todayEnd);
        BigDecimal yesterdayRevenue = saleRepository.sumNetAmountByDateRange(yesterdayStart, todayStart);
        Long yesterdaySales = saleRepository.countByDateRange(yesterdayStart, todayStart);

        long totalProducts = productRepository.count();
        long lowStock = productRepository.countByStockQuantityLessThanAndIsActiveTrue(BigDecimal.TEN);
        long totalCustomers = customerRepository.count();
        long activeCustomers = customerRepository.findByIsActiveTrueOrderByFullName().size();

        DashboardStats stats = DashboardStats.builder()
                .todaySales(todaySales != null ? todaySales : 0L)
                .todayRevenue(todayRevenue != null ? todayRevenue : BigDecimal.ZERO)
                .yesterdaySales(yesterdaySales != null ? yesterdaySales : 0L)
                .yesterdayRevenue(yesterdayRevenue != null ? yesterdayRevenue : BigDecimal.ZERO)
                .totalProducts(totalProducts)
                .lowStockProducts(lowStock)
                .totalCustomers(totalCustomers)
                .activeCustomers(activeCustomers)
                .build();

        return ResponseEntity.ok(ApiResponse.ok(stats));
    }

    /**
     * Sotuv hisoboti — berilgan sana oralig'i uchun.
     * Qaytaradi: umumiy, kunlik, top mahsulotlar, to'lov turlari bo'yicha.
     */
    @GetMapping("/sales")
    @Operation(summary = "Sotuv hisoboti (from - to)")
    public ResponseEntity<ApiResponse<SalesReport>> getSalesReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDateTime fromDt = from.atStartOfDay();
        LocalDateTime toDt = to.plusDays(1).atStartOfDay();

        BigDecimal totalRevenue = saleRepository.sumNetAmountByDateRange(fromDt, toDt);
        Long totalSales = saleRepository.countByDateRange(fromDt, toDt);
        BigDecimal avgOrderValue = saleRepository.avgNetAmountByDateRange(fromDt, toDt);
        BigDecimal totalDiscount = saleRepository.sumDiscountByDateRange(fromDt, toDt);

        List<DailySaleDto> dailySales = parseDailySales(saleRepository.findDailySales(fromDt, toDt));
        List<TopProductDto> topProducts = parseTopProducts(saleRepository.findTopProducts(fromDt, toDt));
        List<PaymentBreakdownDto> paymentBreakdown = parsePaymentStats(saleRepository.findPaymentStats(fromDt, toDt));

        SalesReport report = SalesReport.builder()
                .totalSales(totalSales != null ? totalSales : 0L)
                .totalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO)
                .avgOrderValue(avgOrderValue != null ? avgOrderValue.setScale(0, RoundingMode.HALF_UP) : BigDecimal.ZERO)
                .totalDiscount(totalDiscount != null ? totalDiscount : BigDecimal.ZERO)
                .dailySales(dailySales)
                .topProducts(topProducts)
                .paymentBreakdown(paymentBreakdown)
                .build();

        return ResponseEntity.ok(ApiResponse.ok(report));
    }

    /**
     * Kassir hisoboti — berilgan sana oralig'i uchun har bir kassir statistikasi.
     */
    @GetMapping("/cashier")
    @Operation(summary = "Kassir hisoboti (from - to)")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<List<CashierReport>>> getCashierReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDateTime fromDt = from.atStartOfDay();
        LocalDateTime toDt = to.plusDays(1).atStartOfDay();

        List<Object[]> rows = saleRepository.findCashierStats(fromDt, toDt);
        List<CashierReport> result = new ArrayList<>();

        for (Object[] row : rows) {
            result.add(CashierReport.builder()
                    .cashierName(row[0] != null ? row[0].toString() : "Unknown")
                    .cashierId(row[1] != null ? Long.parseLong(row[1].toString()) : null)
                    .salesCount(row[2] != null ? Long.parseLong(row[2].toString()) : 0L)
                    .totalRevenue(row[3] != null ? new BigDecimal(row[3].toString()) : BigDecimal.ZERO)
                    .avgOrderValue(row[4] != null
                            ? new BigDecimal(row[4].toString()).setScale(0, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO)
                    .build());
        }

        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    /**
     * CSV eksport — berilgan sana oralig'i uchun.
     * Content-Type: text/csv, fayl nomi: sales-report.csv
     */
    @GetMapping("/export")
    @Operation(summary = "CSV eksport (sotuvlar)")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'MANAGER')")
    public void exportCsv(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            HttpServletResponse response) throws IOException {
        LocalDateTime fromDt = from.atStartOfDay();
        LocalDateTime toDt = to.plusDays(1).atStartOfDay();

        response.setContentType("text/csv; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition",
                "attachment; filename=\"sales-report-" + from + "-" + to + ".csv\"");

        // BOM for Excel UTF-8 compatibility
        response.getOutputStream().write(0xEF);
        response.getOutputStream().write(0xBB);
        response.getOutputStream().write(0xBF);

        PrintWriter writer = response.getWriter();
        writer.println("Sana,Sotuvlar soni,Daromad (so'm)");

        List<Object[]> rows = saleRepository.findDailySales(fromDt, toDt);
        for (Object[] row : rows) {
            String date = row[0] != null ? row[0].toString() : "";
            String revenue = row[1] != null ? row[1].toString() : "0";
            String count = row[2] != null ? row[2].toString() : "0";
            writer.println(date + "," + count + "," + revenue);
        }

        // Umumiy qator
        BigDecimal totalRevenue = saleRepository.sumNetAmountByDateRange(fromDt, toDt);
        Long totalCount = saleRepository.countByDateRange(fromDt, toDt);
        writer.println("JAMI," + (totalCount != null ? totalCount : 0) +
                "," + (totalRevenue != null ? totalRevenue : BigDecimal.ZERO));

        writer.flush();
    }

    // -------------------------------------------------------------------------
    // Parse helpers
    // -------------------------------------------------------------------------

    private List<DailySaleDto> parseDailySales(List<Object[]> rows) {
        List<DailySaleDto> result = new ArrayList<>();
        for (Object[] row : rows) {
            result.add(DailySaleDto.builder()
                    .date(row[0] != null ? row[0].toString() : "")
                    .revenue(row[1] != null ? new BigDecimal(row[1].toString()) : BigDecimal.ZERO)
                    .count(row[2] != null ? Long.parseLong(row[2].toString()) : 0L)
                    .build());
        }
        return result;
    }

    private List<TopProductDto> parseTopProducts(List<Object[]> rows) {
        List<TopProductDto> result = new ArrayList<>();
        for (Object[] row : rows) {
            result.add(TopProductDto.builder()
                    .name(row[0] != null ? row[0].toString() : "Unknown")
                    .quantity(row[1] != null ? new BigDecimal(row[1].toString()).doubleValue() : 0.0)
                    .revenue(row[2] != null ? new BigDecimal(row[2].toString()) : BigDecimal.ZERO)
                    .build());
        }
        return result;
    }

    private List<PaymentBreakdownDto> parsePaymentStats(List<Object[]> rows) {
        List<PaymentBreakdownDto> result = new ArrayList<>();
        for (Object[] row : rows) {
            result.add(PaymentBreakdownDto.builder()
                    .method(row[0] != null ? row[0].toString() : "Unknown")
                    .amount(row[1] != null ? new BigDecimal(row[1].toString()) : BigDecimal.ZERO)
                    .count(row[2] != null ? Long.parseLong(row[2].toString()) : 0L)
                    .build());
        }
        return result;
    }

    // -------------------------------------------------------------------------
    // Response DTOs
    // -------------------------------------------------------------------------

    @Data @Builder
    public static class DashboardStats {
        private Long todaySales;
        private BigDecimal todayRevenue;
        private Long yesterdaySales;
        private BigDecimal yesterdayRevenue;
        private Long totalProducts;
        private Long lowStockProducts;
        private Long totalCustomers;
        private Long activeCustomers;
    }

    @Data @Builder
    public static class SalesReport {
        private Long totalSales;
        private BigDecimal totalRevenue;
        private BigDecimal avgOrderValue;
        private BigDecimal totalDiscount;
        private List<DailySaleDto> dailySales;
        private List<TopProductDto> topProducts;
        private List<PaymentBreakdownDto> paymentBreakdown;
    }

    @Data @Builder
    public static class DailySaleDto {
        private String date;
        private BigDecimal revenue;
        private Long count;
    }

    @Data @Builder
    public static class TopProductDto {
        private String name;
        private Double quantity;
        private BigDecimal revenue;
    }

    @Data @Builder
    public static class PaymentBreakdownDto {
        private String method;
        private BigDecimal amount;
        private Long count;
    }

    @Data @Builder
    public static class CashierReport {
        private Long cashierId;
        private String cashierName;
        private Long salesCount;
        private BigDecimal totalRevenue;
        private BigDecimal avgOrderValue;
    }
}
