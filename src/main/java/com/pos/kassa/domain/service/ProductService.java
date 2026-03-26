package com.pos.kassa.domain.service;

import com.pos.kassa.domain.dto.PageResponse;
import com.pos.kassa.domain.dto.ProductDto;
import com.pos.kassa.domain.entity.Category;
import com.pos.kassa.domain.entity.Product;
import com.pos.kassa.domain.entity.StockMovement;
import com.pos.kassa.domain.entity.User;
import com.pos.kassa.domain.repository.CategoryRepository;
import com.pos.kassa.domain.repository.ProductRepository;
import com.pos.kassa.domain.repository.StockMovementRepository;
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
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final StockMovementRepository stockMovementRepository;
    private final UserRepository userRepository;

    /**
     * Paginated mahsulotlar ro'yxati.
     * Filter parametrlari: search (nom/barcode), categoryId, lowStock (boolean), isActive (boolean).
     */
    @Transactional(readOnly = true)
    public PageResponse<ProductDto.Response> getAll(String search, Long categoryId,
                                                    Boolean lowStock, Boolean isActive,
                                                    Pageable pageable) {
        Page<Product> page = productRepository.findByFilters(search, categoryId, lowStock, isActive, pageable);
        return PageResponse.of(page.map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public ProductDto.Response getById(Long id) {
        return toResponse(findById(id));
    }

    @Transactional(readOnly = true)
    public ProductDto.Response getByBarcode(String barcode) {
        return toResponse(productRepository.findByBarcode(barcode)
                .orElseThrow(() -> new ResourceNotFoundException("Barcode topilmadi: " + barcode)));
    }

    @Transactional(readOnly = true)
    public List<ProductDto.Response> search(String query) {
        return productRepository.searchActive(query).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /** Paginatsiyasiz barcha aktiv mahsulotlar — Flutter sync uchun. */
    @Transactional(readOnly = true)
    public List<ProductDto.Response> getAllForSync() {
        return productRepository.findAllActiveWithCategory().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductDto.Response> getLowStock() {
        return productRepository.findLowStockProducts().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductDto.Response create(ProductDto.CreateRequest request) {
        Product product = Product.builder()
                .name(request.getName())
                .barcode(request.getBarcode())
                .unit(request.getUnit() != null ? request.getUnit() : "piece")
                .buyPrice(request.getBuyPrice() != null ? request.getBuyPrice() : BigDecimal.ZERO)
                .sellPrice(request.getSellPrice())
                .stockQuantity(request.getStockQuantity() != null ? request.getStockQuantity() : BigDecimal.ZERO)
                .minStock(request.getMinStock() != null ? request.getMinStock() : BigDecimal.ZERO)
                .imageUrl(request.getImageUrl())
                .description(request.getDescription())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Kategoriya topilmadi"));
            product.setCategory(category);
        }

        return toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductDto.Response update(Long id, ProductDto.UpdateRequest request) {
        Product product = findById(id);
        product.setName(request.getName());
        product.setBarcode(request.getBarcode());
        product.setUnit(request.getUnit());
        product.setBuyPrice(request.getBuyPrice() != null ? request.getBuyPrice() : BigDecimal.ZERO);
        product.setSellPrice(request.getSellPrice());
        product.setStockQuantity(request.getStockQuantity() != null ? request.getStockQuantity() : BigDecimal.ZERO);
        product.setMinStock(request.getMinStock() != null ? request.getMinStock() : BigDecimal.ZERO);
        product.setImageUrl(request.getImageUrl());
        product.setDescription(request.getDescription());
        if (request.getIsActive() != null) product.setIsActive(request.getIsActive());

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Kategoriya topilmadi"));
            product.setCategory(category);
        } else {
            product.setCategory(null);
        }

        return toResponse(productRepository.save(product));
    }

    /** Soft delete — isActive = false. */
    @Transactional
    public void delete(Long id) {
        Product product = findById(id);
        product.setIsActive(false);
        productRepository.save(product);
        log.info("Product deactivated: id={}", id);
    }

    /**
     * Stock miqdorini o'zgartirish.
     * type=ADD: mavjudga qo'shish
     * type=SUBTRACT: mavjuddan ayirish (manfiy bo'lsa xato)
     * type=SET: to'g'ridan-to'g'ri o'rnatish
     */
    @Transactional
    public ProductDto.Response updateStock(Long id, ProductDto.StockUpdateRequest request) {
        Product product = findById(id);
        BigDecimal beforeQty = product.getStockQuantity();
        BigDecimal afterQty;
        StockMovement.MovementType movementType;

        switch (request.getType().toUpperCase()) {
            case "ADD" -> {
                afterQty = beforeQty.add(request.getQuantity());
                movementType = StockMovement.MovementType.IN;
            }
            case "SUBTRACT" -> {
                afterQty = beforeQty.subtract(request.getQuantity());
                if (afterQty.compareTo(BigDecimal.ZERO) < 0) {
                    throw new BusinessException("Stock yetarli emas. Mavjud: " + beforeQty);
                }
                movementType = StockMovement.MovementType.OUT;
            }
            case "SET" -> {
                afterQty = request.getQuantity();
                movementType = StockMovement.MovementType.ADJUSTMENT;
            }
            default -> throw new BusinessException("Noto'g'ri tur: " + request.getType() +
                    ". Qabul qilinadigan: ADD, SUBTRACT, SET");
        }

        product.setStockQuantity(afterQty);
        productRepository.save(product);

        // Stock harakati yozuvi
        User currentUser = getCurrentUser();
        StockMovement movement = StockMovement.builder()
                .product(product)
                .type(movementType)
                .quantity(request.getQuantity())
                .beforeQty(beforeQty)
                .afterQty(afterQty)
                .referenceType("MANUAL")
                .note(request.getReason())
                .createdBy(currentUser)
                .build();
        stockMovementRepository.save(movement);

        log.info("Stock updated: productId={}, type={}, before={}, after={}", id, request.getType(), beforeQty, afterQty);
        return toResponse(product);
    }

    Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
    }

    ProductDto.Response toResponse(Product p) {
        return ProductDto.Response.builder()
                .id(p.getId())
                .name(p.getName())
                .barcode(p.getBarcode())
                .categoryId(p.getCategory() != null ? p.getCategory().getId() : null)
                .categoryName(p.getCategory() != null ? p.getCategory().getName() : null)
                .unit(p.getUnit())
                .buyPrice(p.getBuyPrice())
                .sellPrice(p.getSellPrice())
                .stockQuantity(p.getStockQuantity())
                .minStock(p.getMinStock())
                .imageUrl(p.getImageUrl())
                .description(p.getDescription())
                .isActive(p.getIsActive())
                .isLowStock(p.isLowStock())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username).orElse(null);
    }
}
