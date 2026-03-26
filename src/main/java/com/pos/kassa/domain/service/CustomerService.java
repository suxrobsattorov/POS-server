package com.pos.kassa.domain.service;

import com.pos.kassa.domain.dto.PageResponse;
import com.pos.kassa.domain.entity.Customer;
import com.pos.kassa.domain.repository.CustomerRepository;
import com.pos.kassa.exception.ConflictException;
import com.pos.kassa.exception.ResourceNotFoundException;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository repository;

    /** Paginated mijozlar ro'yxati, ixtiyoriy search filtri bilan. */
    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> getAll(String search, Pageable pageable) {
        Page<Customer> page;
        if (search != null && !search.isBlank()) {
            page = repository.findByNameOrPhonePageable(search, search, pageable);
        } else {
            page = repository.findByIsActiveTrueOrderByFullNamePageable(pageable);
        }
        return PageResponse.of(page.map(this::toResponse));
    }

    /** Paginatsiyasiz barcha aktiv mijozlar — Flutter sync uchun. */
    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllList() {
        return repository.findByIsActiveTrueOrderByFullName().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CustomerResponse getById(Long id) {
        return toResponse(findById(id));
    }

    /** Telefon bo'yicha qidirish (Flutter kassa ekrani uchun). */
    @Transactional(readOnly = true)
    public CustomerResponse getByPhone(String phone) {
        return toResponse(repository.findByPhone(phone)
                .orElseThrow(() -> new ResourceNotFoundException("Mijoz topilmadi: " + phone)));
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> search(String query) {
        return repository.findByFullNameContainingIgnoreCaseOrPhoneContaining(query, query).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Yangi mijoz yaratish.
     * Telefon raqami unique — mavjud bo'lsa 409 ConflictException.
     */
    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        if (request.getPhone() != null && !request.getPhone().isBlank()) {
            repository.findByPhone(request.getPhone()).ifPresent(existing -> {
                if (Boolean.TRUE.equals(existing.getIsActive())) {
                    throw new ConflictException("Bu telefon raqami allaqachon ro'yxatdan o'tgan: " + request.getPhone());
                }
            });
        }

        Customer customer = Customer.builder()
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .cardNumber(request.getCardNumber())
                .discountPercent(request.getDiscountPercent() != null ? request.getDiscountPercent() : BigDecimal.ZERO)
                .isActive(true)
                .build();
        return toResponse(repository.save(customer));
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerRequest request) {
        Customer customer = findById(id);

        if (request.getPhone() != null && !request.getPhone().isBlank()
                && !request.getPhone().equals(customer.getPhone())) {
            repository.findByPhone(request.getPhone()).ifPresent(existing -> {
                if (!existing.getId().equals(id)) {
                    throw new ConflictException("Bu telefon raqami boshqa mijozda ishlatilmoqda: " + request.getPhone());
                }
            });
        }

        customer.setFullName(request.getFullName());
        customer.setPhone(request.getPhone());
        customer.setCardNumber(request.getCardNumber());
        if (request.getDiscountPercent() != null) customer.setDiscountPercent(request.getDiscountPercent());
        return toResponse(repository.save(customer));
    }

    /** Soft delete. */
    @Transactional
    public void delete(Long id) {
        Customer customer = findById(id);
        customer.setIsActive(false);
        repository.save(customer);
    }

    /**
     * Bonus ball qo'shish yoki ayirish.
     * delta musbat bo'lsa qo'shiladi, manfiy bo'lsa ayiriladi.
     * Agar natija 0 dan past bo'lsa — 0 ga o'rnatiladi.
     */
    @Transactional
    public CustomerResponse updateBonus(Long id, int delta) {
        Customer customer = findById(id);
        int current = customer.getBonusPoints() != null ? customer.getBonusPoints() : 0;
        int updated = Math.max(0, current + delta);
        customer.setBonusPoints(updated);
        return toResponse(repository.save(customer));
    }

    private Customer findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mijoz", id));
    }

    private CustomerResponse toResponse(Customer c) {
        return CustomerResponse.builder()
                .id(c.getId())
                .fullName(c.getFullName())
                .phone(c.getPhone())
                .cardNumber(c.getCardNumber())
                .bonusPoints(c.getBonusPoints())
                .discountPercent(c.getDiscountPercent())
                .totalPurchases(c.getTotalPurchases())
                .isActive(c.getIsActive())
                .createdAt(c.getCreatedAt())
                .build();
    }

    @Data @Builder
    public static class CustomerRequest {
        private String fullName;
        private String phone;
        private String cardNumber;
        private BigDecimal discountPercent;
    }

    @Data @Builder
    public static class CustomerResponse {
        private Long id;
        private String fullName;
        private String phone;
        private String cardNumber;
        private Integer bonusPoints;
        private BigDecimal discountPercent;
        private BigDecimal totalPurchases;
        private Boolean isActive;
        private LocalDateTime createdAt;
    }
}
