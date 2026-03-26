package com.pos.kassa.domain.repository;

import com.pos.kassa.domain.entity.Shift;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ShiftRepository extends JpaRepository<Shift, Long> {

    @Query("SELECT s FROM Shift s WHERE s.cashier.id = :cashierId AND s.status = 'OPEN'")
    Optional<Shift> findOpenByCashierId(@Param("cashierId") Long cashierId);

    @Query("SELECT s FROM Shift s WHERE s.cashier.id = :cashierId ORDER BY s.openedAt DESC")
    Page<Shift> findByCashierId(@Param("cashierId") Long cashierId, Pageable pageable);

    Page<Shift> findAllByOrderByOpenedAtDesc(Pageable pageable);
}
