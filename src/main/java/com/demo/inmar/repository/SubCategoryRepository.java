package com.demo.inmar.repository;

import com.demo.inmar.models.entity.SubCategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SubCategoryRepository extends JpaRepository<SubCategoryEntity, Long> {

    Optional<SubCategoryEntity> findBySubcategoryId(String subcategoryId);

    Optional<SubCategoryEntity> findByCategory_CategoryIdAndSubcategoryId(String categoryId, String subcategoryId);

    void deleteBySubcategoryId(String subcategoryId);

    void deleteByCategory_CategoryIdAndSubcategoryId(String categoryId, String subcategoryId);
}
