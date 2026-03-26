package com.pos.kassa.domain.repository;

import com.pos.kassa.domain.entity.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Long> {
    List<PaymentMethod> findByIsActiveTrueOrderBySortOrder();
    List<PaymentMethod> findAllByOrderBySortOrder();
}
