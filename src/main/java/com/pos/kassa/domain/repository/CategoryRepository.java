package com.pos.kassa.domain.repository;

import com.pos.kassa.domain.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    @Query("SELECT c FROM Category c WHERE c.parent IS NULL AND c.isActive = true ORDER BY c.sortOrder")
    List<Category> findRootCategories();

    List<Category> findByIsActiveTrueOrderBySortOrder();

    List<Category> findByParentIdOrderBySortOrder(Long parentId);
}
