package com.demo.inmar.repository;

import com.demo.inmar.models.entity.SkuEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SkuRepository extends JpaRepository<SkuEntity, Long> {

    Page<SkuEntity> findBySubcategory_SubcategoryId(String subcategoryId, Pageable pageable);

    List<SkuEntity> findByLocation_LocationIdAndDepartment_DepartmentIdAndCategory_CategoryIdAndSubcategory_SubcategoryId(String locationId, String departmentId, String categoryId, String subcategoryId);
}
