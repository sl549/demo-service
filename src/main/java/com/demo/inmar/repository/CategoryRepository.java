package com.demo.inmar.repository;

import com.demo.inmar.models.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {

    Optional<CategoryEntity> findByCategoryId(String categoryId);

    Optional<CategoryEntity> findByDepartment_DepartmentIdAndCategoryId(String departmentId, String categoryId);

    void deleteByCategoryId(String categoryId);

    void deleteByDepartment_DepartmentIdAndCategoryId(String departmentId, String categoryId);
}
