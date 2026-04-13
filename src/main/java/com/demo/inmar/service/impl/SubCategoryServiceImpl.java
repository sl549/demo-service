package com.demo.inmar.service.impl;

import com.demo.inmar.exceptions.CategoryNotFoundException;
import com.demo.inmar.exceptions.DepartmentNotFoundException;
import com.demo.inmar.exceptions.LocationNotFoundException;
import com.demo.inmar.exceptions.SubCategoryNotFoundException;
import com.demo.inmar.models.Subcategory;
import com.demo.inmar.models.dto.SubCategoryDTO;
import com.demo.inmar.models.entity.CategoryEntity;
import com.demo.inmar.models.entity.DepartmentEntity;
import com.demo.inmar.models.entity.LocationEntity;
import com.demo.inmar.models.entity.SubCategoryEntity;
import com.demo.inmar.repository.CategoryRepository;
import com.demo.inmar.repository.DepartmentsRepository;
import com.demo.inmar.repository.LocationRepository;
import com.demo.inmar.repository.SubCategoryRepository;
import com.demo.inmar.service.SubCategoryService;
import com.demo.inmar.utils.ServiceUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class SubCategoryServiceImpl implements SubCategoryService {

    private final SubCategoryRepository subCategoryRepository;
    private final CategoryRepository categoryRepository;
    private final DepartmentsRepository departmentsRepository;
    private final LocationRepository locationRepository;

    public SubCategoryServiceImpl(SubCategoryRepository subCategoryRepository, CategoryRepository categoryRepository, DepartmentsRepository departmentsRepository, LocationRepository locationRepository) {
        this.subCategoryRepository = subCategoryRepository;
        this.categoryRepository = categoryRepository;
        this.departmentsRepository = departmentsRepository;
        this.locationRepository = locationRepository;
    }

    @Override
    @Transactional
    public SubCategoryDTO createSubCategory(String locationId, String departmentId, String categoryId, Subcategory subcategory) {
        log.debug("Attempt to make database entry for subcategory locationId: {}, departmentId: {}, categoryId: {}", locationId, departmentId, categoryId);

        LocationEntity existingLocationRecord = locationRepository.findByLocationId(locationId)
                .orElseThrow(() -> new LocationNotFoundException(locationId));

        DepartmentEntity existingDepartmentRecord = departmentsRepository.findByLocation_LocationIdAndDepartmentId(locationId, departmentId)
                .orElseThrow(() -> new DepartmentNotFoundException(locationId, departmentId));

        CategoryEntity existingCategoryRecord = categoryRepository.findByDepartment_DepartmentIdAndCategoryId(departmentId, categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(locationId, departmentId, categoryId));

        SubCategoryEntity subCategoryEntity = new SubCategoryEntity();
        subCategoryEntity.setSubcategoryId(ServiceUtils.guidGenerator());
        subCategoryEntity.setSubcategoryCode(subcategory.getCode());
        subCategoryEntity.setSubcategoryDesc(subcategory.getDescription());
        subCategoryEntity.setCategory(existingCategoryRecord);

        SubCategoryEntity savedSubCategory = subCategoryRepository.save(subCategoryEntity);

        return SubCategoryDTO.builder()
                .subCategoryId(savedSubCategory.getSubcategoryId())
                .subCategoryCode(savedSubCategory.getSubcategoryCode())
                .subCategoryDescription(savedSubCategory.getSubcategoryDesc())
                .categoryId(savedSubCategory.getCategory().getCategoryId())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public SubCategoryDTO getSubCategory(String locationId, String departmentId, String categoryId, String subcategoryId) {
        log.debug("Fetch record from db for locationId: {}, departmentId: {}, categoryId: {}, subcategoryId: {}", locationId, departmentId, categoryId, subcategoryId);

        SubCategoryEntity foundSubCategory = subCategoryRepository.findByCategory_CategoryIdAndSubcategoryId(categoryId, subcategoryId)
                .orElseThrow(() -> new SubCategoryNotFoundException(locationId, departmentId, categoryId, subcategoryId));

        return SubCategoryDTO.builder()
                .subCategoryId(foundSubCategory.getSubcategoryId())
                .subCategoryCode(foundSubCategory.getSubcategoryCode())
                .subCategoryDescription(foundSubCategory.getSubcategoryDesc())
                .categoryId(foundSubCategory.getCategory().getCategoryId())
                .build();
    }

    @Override
    @Transactional
    public SubCategoryDTO updateSubCategory(String locationId, String departmentId, String categoryId, String subcategoryId, Subcategory subcategory) {
        log.debug("Attempt to update locationId: {}, departmentId: {}, categoryId: {}, subcategoryId: {}", locationId, departmentId, categoryId, subcategoryId);

        SubCategoryEntity foundSubCategory = subCategoryRepository.findByCategory_CategoryIdAndSubcategoryId(categoryId, subcategoryId)
                .orElseThrow(() -> new SubCategoryNotFoundException(locationId, departmentId, categoryId, subcategoryId));

        foundSubCategory.setSubcategoryCode(subcategory.getCode());
        foundSubCategory.setSubcategoryDesc(subcategory.getDescription());
        foundSubCategory.setUpdatedDateTime(new Date());

        return SubCategoryDTO.builder()
                .subCategoryId(foundSubCategory.getSubcategoryId())
                .subCategoryCode(foundSubCategory.getSubcategoryCode())
                .subCategoryDescription(foundSubCategory.getSubcategoryDesc())
                .categoryId(foundSubCategory.getCategory().getCategoryId())
                .build();
    }

    @Override
    @Transactional
    public void deleteSubCategory(String locationId, String departmentId, String categoryId, String subcategoryId) {
        log.debug("Attempt to delete locationId: {}, departmentId: {}, categoryId: {}, subcategoryId: {}", locationId, departmentId, categoryId, subcategoryId);

        subCategoryRepository.findByCategory_CategoryIdAndSubcategoryId(categoryId, subcategoryId)
                .ifPresentOrElse(
                        foundEntity -> subCategoryRepository.deleteByCategory_CategoryIdAndSubcategoryId(categoryId, subcategoryId),
                        () -> {
                            throw new SubCategoryNotFoundException(locationId, departmentId, categoryId, subcategoryId);
                        });
    }

    @Override
    public List<SubCategoryDTO> listSubCategories(String locationId, String departmentId, String categoryId, Integer page, Integer limit) {
        try {
            Pageable pageable = PageRequest.of(page - 1, limit);
            Page<SubCategoryEntity> subCategoryEntities = subCategoryRepository.findAll(pageable);

            return subCategoryEntities.getContent()
                    .stream()
                    .map(subCategoryEntity -> SubCategoryDTO.builder()
                            .subCategoryId(subCategoryEntity.getSubcategoryId())
                            .subCategoryCode(subCategoryEntity.getSubcategoryCode())
                            .subCategoryDescription(subCategoryEntity.getSubcategoryDesc())
                            .categoryId(subCategoryEntity.getCategory().getCategoryId())
                            .build())
                    .toList();

        } catch (Exception e) {
            log.error("Unable to fetch subcategory records for page: {}, limit: {}", page, limit);
            throw e;
        }
    }
}
