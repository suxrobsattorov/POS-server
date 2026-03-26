package com.pos.kassa.domain.repository;

import com.pos.kassa.domain.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByPhone(String phone);
    Optional<Customer> findByCardNumber(String cardNumber);

    List<Customer> findByIsActiveTrueOrderByFullName();
    List<Customer> findByFullNameContainingIgnoreCaseOrPhoneContaining(String name, String phone);

    /** Paginated — barcha aktiv mijozlar. */
    @Query("SELECT c FROM Customer c WHERE c.isActive = true ORDER BY c.fullName")
    Page<Customer> findByIsActiveTrueOrderByFullNamePageable(Pageable pageable);

    /** Paginated — ism yoki telefon bo'yicha qidirish. */
    @Query("SELECT c FROM Customer c WHERE " +
           "LOWER(c.fullName) LIKE LOWER(CONCAT('%', :name, '%')) OR " +
           "c.phone LIKE CONCAT('%', :phone, '%')")
    Page<Customer> findByNameOrPhonePageable(
            @Param("name") String name,
            @Param("phone") String phone,
            Pageable pageable);
}
