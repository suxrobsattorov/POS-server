package com.pos.kassa.domain.service;

import com.pos.kassa.domain.entity.PaymentMethod;
import com.pos.kassa.domain.repository.PaymentMethodRepository;
import com.pos.kassa.domain.repository.PaymentRepository;
import com.pos.kassa.exception.ConflictException;
import com.pos.kassa.exception.ResourceNotFoundException;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentMethodService {

    private final PaymentMethodRepository repository;
    private final PaymentRepository paymentRepository;

    @Transactional(readOnly = true)
    public List<PaymentMethodResponse> getAll() {
        return repository.findAllByOrderBySortOrder().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PaymentMethodResponse> getActive() {
        return repository.findByIsActiveTrueOrderBySortOrder().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public PaymentMethodResponse create(PaymentMethodRequest request) {
        PaymentMethod pm = PaymentMethod.builder()
                .name(request.getName())
                .type(request.getType())
                .icon(request.getIcon())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .sortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0)
                .configJson(request.getConfigJson())
                .build();
        return toResponse(repository.save(pm));
    }

    @Transactional
    public PaymentMethodResponse update(Long id, PaymentMethodRequest request) {
        PaymentMethod pm = findById(id);
        pm.setName(request.getName());
        pm.setType(request.getType());
        pm.setIcon(request.getIcon());
        if (request.getIsActive() != null) pm.setIsActive(request.getIsActive());
        if (request.getSortOrder() != null) pm.setSortOrder(request.getSortOrder());
        pm.setConfigJson(request.getConfigJson());
        return toResponse(repository.save(pm));
    }

    @Transactional
    public PaymentMethodResponse toggle(Long id) {
        PaymentMethod pm = findById(id);
        pm.setIsActive(!Boolean.TRUE.equals(pm.getIsActive()));
        return toResponse(repository.save(pm));
    }

    /**
     * To'lov usulini o'chirish.
     * Agar biror sotuvda ishlatilgan bo'lsa — 409 ConflictException.
     */
    @Transactional
    public void delete(Long id) {
        findById(id);
        if (paymentRepository.existsByPaymentMethodId(id)) {
            throw new ConflictException(
                    "Bu to'lov usuli sotuvlarda ishlatilgan. O'chirib bo'lmaydi, faqat nofaol qilishingiz mumkin.");
        }
        repository.deleteById(id);
    }

    private PaymentMethod findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("To'lov usuli", id));
    }

    private PaymentMethodResponse toResponse(PaymentMethod pm) {
        return PaymentMethodResponse.builder()
                .id(pm.getId())
                .name(pm.getName())
                .type(pm.getType())
                .icon(pm.getIcon())
                .isActive(pm.getIsActive())
                .sortOrder(pm.getSortOrder())
                .configJson(pm.getConfigJson())
                .build();
    }

    @Data @Builder
    public static class PaymentMethodRequest {
        private String name;
        private String type;
        private String icon;
        private Boolean isActive;
        private Integer sortOrder;
        private String configJson;
    }

    @Data @Builder
    public static class PaymentMethodResponse {
        private Long id;
        private String name;
        private String type;
        private String icon;
        private Boolean isActive;
        private Integer sortOrder;
        private String configJson;
    }
}
