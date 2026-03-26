package com.pos.kassa.domain.repository;

import com.pos.kassa.domain.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByBarcode(String barcode);

    List<Product> findAllByIsActiveTrue();

    Page<Product> findByNameContainingIgnoreCaseOrBarcodeContainingIgnoreCase(
            String name, String barcode, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.isActive = true AND " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) OR p.barcode LIKE CONCAT('%', :query, '%'))")
    List<Product> searchActive(@Param("query") String query);

    List<Product> findByCategoryIdAndIsActiveTrue(Long categoryId);

    @Query("SELECT p FROM Product p WHERE p.isActive = true AND p.stockQuantity <= p.minStock")
    List<Product> findLowStockProducts();

    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.category WHERE p.isActive = true ORDER BY p.name")
    List<Product> findAllActiveWithCategory();

    long countByStockQuantityLessThanAndIsActiveTrue(BigDecimal quantity);

    /**
     * Ko'p parametrli filter bilan paginated mahsulotlar.
     * PostgreSQL bilan mos — native SQL + CAST ishlatiladi.
     */
    @Query(value = "SELECT * FROM products p WHERE " +
           "(:search IS NULL OR LOWER(p.name) LIKE LOWER('%' || CAST(:search AS TEXT) || '%') OR p.barcode LIKE '%' || CAST(:search AS TEXT) || '%') AND " +
           "(:categoryId IS NULL OR p.category_id = :categoryId) AND " +
           "(:isActive IS NULL OR p.is_active = :isActive) AND " +
           "(:lowStock IS NULL OR :lowStock = false OR p.stock_quantity <= p.min_stock) " +
           "ORDER BY p.name",
           countQuery = "SELECT COUNT(*) FROM products p WHERE " +
           "(:search IS NULL OR LOWER(p.name) LIKE LOWER('%' || CAST(:search AS TEXT) || '%') OR p.barcode LIKE '%' || CAST(:search AS TEXT) || '%') AND " +
           "(:categoryId IS NULL OR p.category_id = :categoryId) AND " +
           "(:isActive IS NULL OR p.is_active = :isActive) AND " +
           "(:lowStock IS NULL OR :lowStock = false OR p.stock_quantity <= p.min_stock)",
           nativeQuery = true)
    Page<Product> findByFilters(
            @Param("search") String search,
            @Param("categoryId") Long categoryId,
            @Param("lowStock") Boolean lowStock,
            @Param("isActive") Boolean isActive,
            Pageable pageable);
}
