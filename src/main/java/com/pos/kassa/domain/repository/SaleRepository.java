package com.pos.kassa.domain.repository;

import com.pos.kassa.domain.entity.Sale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SaleRepository extends JpaRepository<Sale, Long> {

    Optional<Sale> findBySaleNumber(String saleNumber);

    @Query("SELECT s FROM Sale s LEFT JOIN FETCH s.cashier LEFT JOIN FETCH s.customer LEFT JOIN FETCH s.items WHERE s.id = :id")
    Optional<Sale> findByIdWithDetails(@Param("id") Long id);

    Page<Sale> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<Sale> findByCreatedAtBetweenOrderByCreatedAtDesc(
            LocalDateTime from, LocalDateTime to, Pageable pageable);

    /**
     * Ko'p parametrli filter: from/to, cashierId, customerId, status.
     * PostgreSQL bilan mos — CAST ishlatiladi.
     */
    @Query(value = "SELECT * FROM sales s WHERE " +
           "(:from IS NULL OR s.created_at >= CAST(:from AS TIMESTAMP)) AND " +
           "(:to IS NULL OR s.created_at <= CAST(:to AS TIMESTAMP)) AND " +
           "(:cashierId IS NULL OR s.cashier_id = :cashierId) AND " +
           "(:customerId IS NULL OR s.customer_id = :customerId) AND " +
           "(:status IS NULL OR s.status = :status) " +
           "ORDER BY s.created_at DESC",
           countQuery = "SELECT COUNT(*) FROM sales s WHERE " +
           "(:from IS NULL OR s.created_at >= CAST(:from AS TIMESTAMP)) AND " +
           "(:to IS NULL OR s.created_at <= CAST(:to AS TIMESTAMP)) AND " +
           "(:cashierId IS NULL OR s.cashier_id = :cashierId) AND " +
           "(:customerId IS NULL OR s.customer_id = :customerId) AND " +
           "(:status IS NULL OR s.status = :status)",
           nativeQuery = true)
    Page<Sale> findByFilters(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            @Param("cashierId") Long cashierId,
            @Param("customerId") Long customerId,
            @Param("status") String status,
            Pageable pageable);

    @Query("SELECT COALESCE(SUM(s.netAmount), 0) FROM Sale s WHERE s.status = 'COMPLETED' AND s.createdAt BETWEEN :from AND :to")
    BigDecimal sumNetAmountByDateRange(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query("SELECT COUNT(s) FROM Sale s WHERE s.status = 'COMPLETED' AND s.createdAt BETWEEN :from AND :to")
    Long countByDateRange(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query("SELECT s FROM Sale s WHERE s.createdAt BETWEEN :from AND :to ORDER BY s.createdAt DESC")
    List<Sale> findByDateRange(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query("SELECT MAX(s.saleNumber) FROM Sale s WHERE s.saleNumber LIKE :prefix%")
    String findMaxSaleNumber(@Param("prefix") String prefix);

    @Query("SELECT COUNT(s) FROM Sale s WHERE s.shift.id = :shiftId AND s.status != 'VOIDED'")
    long countByShiftId(@Param("shiftId") Long shiftId);

    @Query(value = "SELECT si.product_name as productName, COALESCE(SUM(si.quantity), 0) as totalQuantity, " +
           "COALESCE(SUM(si.subtotal), 0) as totalRevenue " +
           "FROM sale_items si JOIN sales s ON si.sale_id = s.id " +
           "WHERE s.status = 'COMPLETED' AND s.created_at BETWEEN :from AND :to " +
           "GROUP BY si.product_name ORDER BY totalQuantity DESC LIMIT 20",
           nativeQuery = true)
    List<Object[]> findTopProducts(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query(value = "SELECT p.payment_method_name as methodName, COALESCE(SUM(p.amount), 0) as totalAmount, " +
           "COUNT(p.id) as count " +
           "FROM payments p JOIN sales s ON p.sale_id = s.id " +
           "WHERE s.status = 'COMPLETED' AND s.created_at BETWEEN :from AND :to " +
           "GROUP BY p.payment_method_name",
           nativeQuery = true)
    List<Object[]> findPaymentStats(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query(value = "SELECT DATE(s.created_at) as date, COALESCE(SUM(s.net_amount), 0) as revenue, " +
           "COUNT(s.id) as count " +
           "FROM sales s " +
           "WHERE s.status = 'COMPLETED' AND s.created_at BETWEEN :from AND :to " +
           "GROUP BY DATE(s.created_at) ORDER BY date",
           nativeQuery = true)
    List<Object[]> findDailySales(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query("SELECT COALESCE(AVG(s.netAmount), 0) FROM Sale s WHERE s.status = 'COMPLETED' AND s.createdAt BETWEEN :from AND :to")
    BigDecimal avgNetAmountByDateRange(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query("SELECT COALESCE(SUM(s.discountAmount), 0) FROM Sale s WHERE s.status = 'COMPLETED' AND s.createdAt BETWEEN :from AND :to")
    BigDecimal sumDiscountByDateRange(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query("SELECT COUNT(DISTINCT s.cashier.id) FROM Sale s WHERE s.status = 'COMPLETED' AND s.createdAt BETWEEN :from AND :to")
    Long countUniqueCashiers(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    /** Kassir bo'yicha hisobot. */
    @Query(value = "SELECT u.full_name as cashierName, u.id as cashierId, " +
           "COUNT(s.id) as salesCount, COALESCE(SUM(s.net_amount), 0) as totalRevenue, " +
           "COALESCE(AVG(s.net_amount), 0) as avgOrderValue " +
           "FROM sales s JOIN users u ON s.cashier_id = u.id " +
           "WHERE s.status = 'COMPLETED' AND s.created_at BETWEEN :from AND :to " +
           "GROUP BY u.id, u.full_name ORDER BY totalRevenue DESC",
           nativeQuery = true)
    List<Object[]> findCashierStats(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
