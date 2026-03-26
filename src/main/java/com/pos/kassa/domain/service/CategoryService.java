package com.pos.kassa.domain.service;

import com.pos.kassa.domain.entity.Category;
import com.pos.kassa.domain.repository.CategoryRepository;
import com.pos.kassa.domain.repository.ProductRepository;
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
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAll() {
        return categoryRepository.findByIsActiveTrueOrderBySortOrder().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getTree() {
        return categoryRepository.findRootCategories().stream()
                .map(this::toResponseWithChildren)
                .collect(Collectors.toList());
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        Category category = Category.builder()
                .name(request.getName())
                .color(request.getColor())
                .imageUrl(request.getImageUrl())
                .isActive(true)
                .sortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0)
                .build();

        if (request.getParentId() != null) {
            Category parent = categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Kategoriya topilmadi"));
            category.setParent(parent);
        }

        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kategoriya", id));

        category.setName(request.getName());
        category.setColor(request.getColor());
        category.setImageUrl(request.getImageUrl());
        if (request.getSortOrder() != null) category.setSortOrder(request.getSortOrder());

        if (request.getParentId() != null) {
            Category parent = categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent kategoriya topilmadi"));
            category.setParent(parent);
        } else {
            category.setParent(null);
        }

        return toResponse(categoryRepository.save(category));
    }

    /**
     * Kategoriyani o'chirish.
     * Agar kategoriyada faol mahsulotlar bo'lsa — 409 ConflictException.
     */
    @Transactional
    public void delete(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kategoriya", id));

        List<?> products = productRepository.findByCategoryIdAndIsActiveTrue(id);
        if (!products.isEmpty()) {
            throw new ConflictException("Bu kategoriyada " + products.size() +
                    " ta faol mahsulot mavjud. Avval mahsulotlarni boshqa kategoriyaga o'tkazing.");
        }

        category.setIsActive(false);
        categoryRepository.save(category);
    }

    /** Kategoriya faolligini almashtirish (aktiv/nofaol). */
    @Transactional
    public CategoryResponse toggle(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kategoriya", id));

        category.setIsActive(!Boolean.TRUE.equals(category.getIsActive()));
        return toResponse(categoryRepository.save(category));
    }

    private CategoryResponse toResponse(Category c) {
        return CategoryResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .parentId(c.getParent() != null ? c.getParent().getId() : null)
                .color(c.getColor())
                .imageUrl(c.getImageUrl())
                .isActive(c.getIsActive())
                .sortOrder(c.getSortOrder())
                .build();
    }

    private CategoryResponse toResponseWithChildren(Category c) {
        CategoryResponse resp = toResponse(c);
        resp.setChildren(c.getChildren().stream()
                .filter(child -> Boolean.TRUE.equals(child.getIsActive()))
                .map(this::toResponseWithChildren)
                .collect(Collectors.toList()));
        return resp;
    }

    @Data @Builder
    public static class CategoryRequest {
        private String name;
        private Long parentId;
        private String color;
        private String imageUrl;
        private Integer sortOrder;
    }

    @Data @Builder
    public static class CategoryResponse {
        private Long id;
        private String name;
        private Long parentId;
        private String color;
        private String imageUrl;
        private Boolean isActive;
        private Integer sortOrder;
        private List<CategoryResponse> children;
    }
}
