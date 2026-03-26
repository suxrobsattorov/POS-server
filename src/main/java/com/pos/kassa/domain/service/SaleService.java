package com.pos.kassa.domain.service;

import com.pos.kassa.domain.dto.PageResponse;
import com.pos.kassa.domain.dto.SaleDto;
import com.pos.kassa.domain.entity.*;
import com.pos.kassa.domain.repository.*;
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
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final StockMovementRepository stockMovementRepository;
    private final UserRepository userRepository;
    private final ShiftRepository shiftRepository;

    /**
     * Atomik sotuv yaratish:
     * stock kamaytirish + sale_items + payments + customer update — bir transaksiyada.
     */
    @Transactional
    public SaleDto.Response createSale(SaleDto.CreateRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User cashier = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Kassir topilmadi"));

        Shift currentShift = shiftRepository.findOpenByCashierId(cashier.getId()).orElse(null);

        Sale sale = Sale.builder()
                .saleNumber(generateSaleNumber(currentShift))
                .shift(currentShift)
                .cashier(cashier)
                .discountAmount(request.getDiscountAmount() != null ? request.getDiscountAmount() : BigDecimal.ZERO)
                .terminalId(request.getTerminalId())
                .note(request.getNote())
                .status(Sale.SaleStatus.COMPLETED)
                .isSynced(true)
                .build();

        if (request.getCustomerId() != null) {
            Customer customer = customerRepository.findById(request.getCustomerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Mijoz topilmadi"));
            sale.setCustomer(customer);
        }

        BigDecimal totalAmount = processItems(request.getItems(), sale, cashier);
        BigDecimal discountAmount = request.getDiscountAmount() != null ? request.getDiscountAmount() : BigDecimal.ZERO;
        BigDecimal netAmount = totalAmount.subtract(discountAmount).max(BigDecimal.ZERO);

        sale.setTotalAmount(totalAmount);
        sale.setDiscountAmount(discountAmount);
        sale.setNetAmount(netAmount);

        BigDecimal totalPayment = request.getPayments().stream()
                .map(SaleDto.PaymentRequest::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalPayment.compareTo(netAmount) < 0) {
            throw new BusinessException("To'lov summasi yetarli emas. Kerak: " + netAmount + ", berilgan: " + totalPayment);
        }

        processPayments(request.getPayments(), sale);

        if (sale.getCustomer() != null) {
            Customer customer = sale.getCustomer();
            customer.setTotalPurchases(customer.getTotalPurchases().add(netAmount));
            customerRepository.save(customer);
        }

        Sale savedSale = saleRepository.save(sale);

        // Stock harakatlari reference_id ni to'g'irlash
        updateStockMovementReferences(savedSale);

        log.info("Sale created: {} by {}", savedSale.getSaleNumber(), username);
        return toResponse(savedSale);
    }

    /**
     * Paginated sotuvlar ro'yxati.
     * Barcha filter parametrlari ixtiyoriy.
     */
    @Transactional(readOnly = true)
    public PageResponse<SaleDto.Response> getAll(LocalDate from, LocalDate to,
                                                  Long cashierId, Long customerId,
                                                  String status, Pageable pageable) {
        LocalDateTime fromDt = from != null ? from.atStartOfDay() : null;
        LocalDateTime toDt = to != null ? to.plusDays(1).atStartOfDay() : null;
        String statusStr = (status != null && !status.isBlank()) ? status.toUpperCase() : null;

        // PostgreSQL null param workaround: filter dinamik ravishda qo'llanadi
        Page<Sale> page;
        if (fromDt == null && toDt == null && cashierId == null && customerId == null && statusStr == null) {
            page = saleRepository.findAllByOrderByCreatedAtDesc(pageable);
        } else {
            page = saleRepository.findByFilters(fromDt, toDt, cashierId, customerId, statusStr, pageable);
        }
        return PageResponse.of(page.map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public SaleDto.Response getById(Long id) {
        return toResponse(saleRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sotuv topilmadi: " + id)));
    }

    /**
     * Sotuvni bekor qilish.
     * Status = VOIDED, stock qaytariladi.
     */
    @Transactional
    public SaleDto.Response voidSale(Long id, String reason) {
        Sale sale = saleRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sotuv topilmadi: " + id));

        if (sale.getStatus() == Sale.SaleStatus.VOIDED) {
            throw new BusinessException("Sotuv allaqachon bekor qilingan");
        }

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User cashier = userRepository.findByUsername(username).orElse(null);

        for (SaleItem item : sale.getItems()) {
            if (item.getProduct() != null) {
                Product product = item.getProduct();
                BigDecimal beforeQty = product.getStockQuantity();
                BigDecimal afterQty = beforeQty.add(item.getQuantity());
                product.setStockQuantity(afterQty);
                productRepository.save(product);

                StockMovement movement = StockMovement.builder()
                        .product(product)
                        .type(StockMovement.MovementType.IN)
                        .quantity(item.getQuantity())
                        .beforeQty(beforeQty)
                        .afterQty(afterQty)
                        .referenceId(sale.getId())
                        .referenceType("VOID")
                        .note("Sotuv bekor qilindi. " + (reason != null ? reason : ""))
                        .createdBy(cashier)
                        .build();
                stockMovementRepository.save(movement);
            }
        }

        sale.setStatus(Sale.SaleStatus.VOIDED);
        if (reason != null && !reason.isBlank()) {
            sale.setNote(reason);
        }

        log.info("Sale voided: {} by {}", sale.getSaleNumber(), username);
        return toResponse(saleRepository.save(sale));
    }

    /**
     * Offline sotuvlarni batch-sync qilish.
     * Har bir sotuv alohida bajariladi — xato bo'lsa faqat shu sotuv failed bo'ladi.
     */
    @Transactional
    public SaleDto.BatchSyncResponse batchSync(SaleDto.BatchSyncRequest request) {
        List<SaleDto.SyncResult> results = new ArrayList<>();
        int synced = 0;
        int failed = 0;

        for (SaleDto.SyncItem syncItem : request.getSales()) {
            try {
                SaleDto.Response response = createSale(syncItem);
                results.add(SaleDto.SyncResult.builder()
                        .offlineId(syncItem.getOfflineId())
                        .success(true)
                        .saleId(response.getId())
                        .saleNumber(response.getSaleNumber())
                        .build());
                synced++;
            } catch (Exception e) {
                log.warn("Batch sync failed for offlineId={}: {}", syncItem.getOfflineId(), e.getMessage());
                results.add(SaleDto.SyncResult.builder()
                        .offlineId(syncItem.getOfflineId())
                        .success(false)
                        .error(e.getMessage())
                        .build());
                failed++;
            }
        }

        log.info("Batch sync completed: synced={}, failed={}", synced, failed);
        return SaleDto.BatchSyncResponse.builder()
                .synced(synced)
                .failed(failed)
                .results(results)
                .build();
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private BigDecimal processItems(List<SaleDto.ItemRequest> itemRequests, Sale sale, User cashier) {
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (SaleDto.ItemRequest itemReq : itemRequests) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Mahsulot topilmadi: " + itemReq.getProductId()));

            if (!Boolean.TRUE.equals(product.getIsActive())) {
                throw new BusinessException("Mahsulot faol emas: " + product.getName());
            }

            if (product.getStockQuantity().compareTo(itemReq.getQuantity()) < 0) {
                throw new BusinessException("Yetarli stock yo'q: " + product.getName() +
                        " (mavjud: " + product.getStockQuantity() + ")");
            }

            BigDecimal unitPrice = product.getSellPrice();
            BigDecimal discountPercent = itemReq.getDiscountPercent() != null
                    ? itemReq.getDiscountPercent() : BigDecimal.ZERO;
            BigDecimal discountedPrice = unitPrice.multiply(
                    BigDecimal.ONE.subtract(discountPercent.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)));
            BigDecimal subtotal = discountedPrice.multiply(itemReq.getQuantity()).setScale(2, RoundingMode.HALF_UP);

            SaleItem item = SaleItem.builder()
                    .product(product)
                    .productName(product.getName())
                    .barcode(product.getBarcode())
                    .quantity(itemReq.getQuantity())
                    .unitPrice(unitPrice)
                    .discountPercent(discountPercent)
                    .subtotal(subtotal)
                    .build();

            sale.addItem(item);
            totalAmount = totalAmount.add(subtotal);

            BigDecimal beforeQty = product.getStockQuantity();
            BigDecimal afterQty = beforeQty.subtract(itemReq.getQuantity());
            product.setStockQuantity(afterQty);
            productRepository.save(product);

            StockMovement movement = StockMovement.builder()
                    .product(product)
                    .type(StockMovement.MovementType.OUT)
                    .quantity(itemReq.getQuantity())
                    .beforeQty(beforeQty)
                    .afterQty(afterQty)
                    .referenceType("SALE")
                    .createdBy(cashier)
                    .build();
            stockMovementRepository.save(movement);
        }

        return totalAmount;
    }

    private void processPayments(List<SaleDto.PaymentRequest> paymentRequests, Sale sale) {
        for (SaleDto.PaymentRequest payReq : paymentRequests) {
            PaymentMethod paymentMethod = paymentMethodRepository.findById(payReq.getPaymentMethodId())
                    .orElseThrow(() -> new ResourceNotFoundException("To'lov usuli topilmadi: " + payReq.getPaymentMethodId()));

            Payment payment = Payment.builder()
                    .paymentMethod(paymentMethod)
                    .paymentMethodName(paymentMethod.getName())
                    .amount(payReq.getAmount())
                    .referenceNumber(payReq.getReferenceNumber())
                    .status("SUCCESS")
                    .build();

            sale.addPayment(payment);
        }
    }

    private void updateStockMovementReferences(Sale savedSale) {
        stockMovementRepository.findAll().stream()
                .filter(m -> m.getReferenceId() == null && "SALE".equals(m.getReferenceType()))
                .forEach(m -> {
                    m.setReferenceId(savedSale.getId());
                    stockMovementRepository.save(m);
                });
    }

    private String generateSaleNumber(Shift shift) {
        if (shift != null && shift.getShiftLetter() != null) {
            String letter = shift.getShiftLetter();
            long count = saleRepository.countByShiftId(shift.getId());
            return letter + (count + 1);
        }
        String datePrefix = LocalDate.now().toString().replace("-", "");
        String maxNumber = saleRepository.findMaxSaleNumber(datePrefix + "-");
        long seq = 1;
        if (maxNumber != null && maxNumber.contains("-")) {
            try {
                seq = Long.parseLong(maxNumber.substring(maxNumber.lastIndexOf("-") + 1)) + 1;
            } catch (NumberFormatException ignored) {}
        }
        return String.format("%s-%04d", datePrefix, seq);
    }

    SaleDto.Response toResponse(Sale s) {
        List<SaleDto.ItemResponse> items = s.getItems() == null ? List.of() :
                s.getItems().stream().map(item -> SaleDto.ItemResponse.builder()
                        .id(item.getId())
                        .productId(item.getProduct() != null ? item.getProduct().getId() : null)
                        .productName(item.getProductName())
                        .barcode(item.getBarcode())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .discountPercent(item.getDiscountPercent())
                        .subtotal(item.getSubtotal())
                        .build()).collect(Collectors.toList());

        List<SaleDto.PaymentResponse> payments = s.getPayments() == null ? List.of() :
                s.getPayments().stream().map(p -> SaleDto.PaymentResponse.builder()
                        .id(p.getId())
                        .paymentMethodName(p.getPaymentMethodName())
                        .amount(p.getAmount())
                        .referenceNumber(p.getReferenceNumber())
                        .status(p.getStatus())
                        .build()).collect(Collectors.toList());

        BigDecimal paidAmount = s.getPayments() == null ? BigDecimal.ZERO :
                s.getPayments().stream()
                        .map(Payment::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal netAmount = s.getNetAmount() != null ? s.getNetAmount() : BigDecimal.ZERO;
        BigDecimal changeAmount = paidAmount.subtract(netAmount).max(BigDecimal.ZERO);

        return SaleDto.Response.builder()
                .id(s.getId())
                .saleNumber(s.getSaleNumber())
                .cashierName(s.getCashier() != null ? s.getCashier().getFullName() : null)
                .customerName(s.getCustomer() != null ? s.getCustomer().getFullName() : null)
                .totalAmount(s.getTotalAmount())
                .discountAmount(s.getDiscountAmount())
                .taxAmount(s.getTaxAmount())
                .netAmount(netAmount)
                .paidAmount(paidAmount)
                .changeAmount(changeAmount)
                .status(s.getStatus().name())
                .terminalId(s.getTerminalId())
                .items(items)
                .payments(payments)
                .createdAt(s.getCreatedAt())
                .build();
    }
}
