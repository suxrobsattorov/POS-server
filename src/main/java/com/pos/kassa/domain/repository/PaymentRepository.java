package com.pos.kassa.domain.repository;

import com.pos.kassa.domain.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /** Berilgan to'lov usuli biror sotuvda ishlatilganmi. */
    boolean existsByPaymentMethodId(Long paymentMethodId);
}
