package com.pos.kassa.domain.service;

import com.pos.kassa.domain.dto.PageResponse;
import com.pos.kassa.domain.dto.ShiftDto;
import com.pos.kassa.domain.entity.Sale;
import com.pos.kassa.domain.entity.Shift;
import com.pos.kassa.domain.entity.User;
import com.pos.kassa.domain.repository.SaleRepository;
import com.pos.kassa.domain.repository.ShiftRepository;
import com.pos.kassa.domain.repository.UserRepository;
import com.pos.kassa.exception.BusinessException;
import com.pos.kassa.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShiftService {

    private final ShiftRepository shiftRepository;
    private final UserRepository userRepository;
    private final SaleRepository saleRepository;

    /** Yangi smena ochish — joriy foydalanuvchi uchun. */
    @Transactional
    public ShiftDto.Response openShift(ShiftDto.OpenRequest request) {
        User cashier = getCurrentUser();

        shiftRepository.findOpenByCashierId(cashier.getId()).ifPresent(s -> {
            throw new BusinessException("Sizda ochiq smena mavjud. Avval smenani yoping.");
        });

        long totalShifts = shiftRepository.count();
        char letter = (char) ('A' + (int)(totalShifts % 26));
        String shiftLetter = String.valueOf(letter);

        Shift shift = Shift.builder()
                .cashier(cashier)
                .openAmount(request.getOpenAmount())
                .shiftLetter(shiftLetter)
                .status(Shift.ShiftStatus.OPEN)
                .build();

        Shift saved = shiftRepository.save(shift);
        log.info("Shift opened: id={} by {}", saved.getId(), cashier.getUsername());
        return toResponse(saved);
    }

    /**
     * Smenani yopish.
     * shiftId null bo'lsa joriy foydalanuvchining ochiq smenasi yopiladi.
     * shiftId ko'rsatilsa o'sha smena yopiladi (ADMIN uchun).
     */
    @Transactional
    public ShiftDto.Response closeShift(Long shiftId, ShiftDto.CloseRequest request) {
        User cashier = getCurrentUser();
        Shift shift;

        if (shiftId != null) {
            shift = shiftRepository.findById(shiftId)
                    .orElseThrow(() -> new ResourceNotFoundException("Smena topilmadi: id=" + shiftId));
            if (!shift.isOpen()) {
                throw new BusinessException("Bu smena allaqachon yopilgan");
            }
        } else {
            shift = shiftRepository.findOpenByCashierId(cashier.getId())
                    .orElseThrow(() -> new BusinessException("Ochiq smena topilmadi"));
        }

        // Smena davomidagi sotuvlar summasi
        List<Sale> shiftSales = saleRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(
                shift.getOpenedAt(), LocalDateTime.now(),
                Pageable.unpaged()
        ).getContent().stream()
                .filter(s -> s.getCashier() != null && s.getCashier().getId().equals(shift.getCashier().getId()))
                .filter(s -> s.getStatus() == Sale.SaleStatus.COMPLETED)
                .toList();

        BigDecimal totalSales = shiftSales.stream()
                .map(Sale::getNetAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        shift.setCloseAmount(request.getCloseAmount());
        shift.setTotalSales(totalSales);
        shift.setTotalCash(totalSales);
        shift.setClosedAt(LocalDateTime.now());
        shift.setStatus(Shift.ShiftStatus.CLOSED);

        Shift saved = shiftRepository.save(shift);
        log.info("Shift closed: id={} by {}, totalSales={}", saved.getId(), cashier.getUsername(), totalSales);
        return toResponse(saved, shiftSales.size());
    }

    /** Joriy foydalanuvchining ochiq smenasi. Yo'q bo'lsa null. */
    @Transactional(readOnly = true)
    public ShiftDto.Response getCurrentShift() {
        User cashier = getCurrentUser();
        Shift shift = shiftRepository.findOpenByCashierId(cashier.getId()).orElse(null);
        if (shift == null) return null;
        return toResponse(shift);
    }

    /** Joriy foydalanuvchining smena tarixi. */
    @Transactional(readOnly = true)
    public PageResponse<ShiftDto.Response> getHistory(Pageable pageable) {
        User cashier = getCurrentUser();
        Page<Shift> page = shiftRepository.findByCashierId(cashier.getId(), pageable);
        return PageResponse.of(page.map(this::toResponse));
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Foydalanuvchi topilmadi"));
    }

    private ShiftDto.Response toResponse(Shift s) {
        return toResponse(s, 0);
    }

    private ShiftDto.Response toResponse(Shift s, int salesCount) {
        return ShiftDto.Response.builder()
                .id(s.getId())
                .cashierId(s.getCashier().getId())
                .cashierName(s.getCashier().getFullName())
                .status(s.getStatus().name())
                .openAmount(s.getOpenAmount())
                .closeAmount(s.getCloseAmount())
                .totalSales(s.getTotalSales())
                .totalCash(s.getTotalCash())
                .openedAt(s.getOpenedAt())
                .closedAt(s.getClosedAt())
                .salesCount(salesCount)
                .build();
    }
}
