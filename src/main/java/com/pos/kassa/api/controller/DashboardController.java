package com.pos.kassa.api.controller;

import com.pos.kassa.common.ApiResponse;
import com.pos.kassa.domain.repository.CustomerRepository;
import com.pos.kassa.domain.repository.ProductRepository;
import com.pos.kassa.domain.repository.SaleRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Dashboard statistikasi — React admin panel uchun.
 * Bugungi va kechagi sotuvlar, haftalik grafik ma'lumotlar.
 */
@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Dashboard statistikasi API")
@SecurityRequirement(name = "bearerAuth")
public class DashboardController {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;

    /**
     * Dashboard asosiy ko'rsatkichlari.
     * Bugungi/kechagi sotuvlar + mahsulot/mijoz soni + haftalik breakdown.
     */
    @GetMapping("/stats")
    @Operation(summary = "Dashboard statistikasi (bugun, kecha, haftalik)")
    public ResponseEntity<ApiResponse<DashboardStats>> getStats() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().plusDays(1).atStartOfDay();
        LocalDateTime yesterdayStart = LocalDate.now().minusDays(1).atStartOfDay();

        BigDecimal todayRevenue = saleRepository.sumNetAmountByDateRange(todayStart, todayEnd);
        Long todaySales = saleRepository.countByDateRange(todayStart, todayEnd);
        BigDecimal yesterdayRevenue = saleRepository.sumNetAmountByDateRange(yesterdayStart, todayStart);
        Long yesterdaySales = saleRepository.countByDateRange(yesterdayStart, todayStart);

        long totalProducts = productRepository.count();
        long totalCustomers = customerRepository.count();

        // Oxirgi 7 kun uchun kunlik breakdown
        LocalDateTime weekStart = LocalDate.now().minusDays(6).atStartOfDay();
        List<Object[]> rawWeekly = saleRepository.findDailySales(weekStart, todayEnd);
        List<WeeklyDataPoint> weeklyData = new ArrayList<>();
        for (Object[] row : rawWeekly) {
            weeklyData.add(WeeklyDataPoint.builder()
                    .date(row[0] != null ? row[0].toString() : "")
                    .revenue(row[1] != null ? new BigDecimal(row[1].toString()) : BigDecimal.ZERO)
                    .sales(row[2] != null ? Long.parseLong(row[2].toString()) : 0L)
                    .build());
        }

        DashboardStats stats = DashboardStats.builder()
                .todaySales(todaySales != null ? todaySales : 0L)
                .todayRevenue(todayRevenue != null ? todayRevenue : BigDecimal.ZERO)
                .yesterdaySales(yesterdaySales != null ? yesterdaySales : 0L)
                .yesterdayRevenue(yesterdayRevenue != null ? yesterdayRevenue : BigDecimal.ZERO)
                .totalProducts(totalProducts)
                .totalCustomers(totalCustomers)
                .weeklyData(weeklyData)
                .build();

        return ResponseEntity.ok(ApiResponse.ok(stats));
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
        private Long totalCustomers;
        private List<WeeklyDataPoint> weeklyData;
    }

    @Data @Builder
    public static class WeeklyDataPoint {
        private String date;
        private BigDecimal revenue;
        private Long sales;
    }
}
