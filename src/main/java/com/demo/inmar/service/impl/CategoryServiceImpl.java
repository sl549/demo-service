package com.demo.inmar.service.impl;

import com.demo.inmar.exceptions.CategoryNotFoundException;
import com.demo.inmar.exceptions.DepartmentNotFoundException;
import com.demo.inmar.exceptions.LocationNotFoundException;
import com.demo.inmar.models.Category;
import com.demo.inmar.models.dto.CategoryDTO;
import com.demo.inmar.models.entity.CategoryEntity;
import com.demo.inmar.models.entity.DepartmentEntity;
import com.demo.inmar.models.entity.LocationEntity;
import com.demo.inmar.repository.CategoryRepository;
import com.demo.inmar.repository.DepartmentsRepository;
import com.demo.inmar.repository.LocationRepository;
import com.demo.inmar.service.CategoryService;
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
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final DepartmentsRepository departmentsRepository;
    private final LocationRepository locationRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository, DepartmentsRepository departmentsRepository, LocationRepository locationRepository) {
        this.categoryRepository = categoryRepository;
        this.departmentsRepository = departmentsRepository;
        this.locationRepository = locationRepository;
    }

    @Override
    @Transactional
    public CategoryDTO createCategory(String locationId, String departmentId, Category category) {
        log.debug("Attempt to make database entry for category locationId: {}, departmentId: {}", locationId, departmentId);

        LocationEntity existingLocationRecord = locationRepository.findByLocationId(locationId)
                .orElseThrow(() -> new LocationNotFoundException(locationId));

        DepartmentEntity existingDepartmentRecord = departmentsRepository.findByLocation_LocationIdAndDepartmentId(locationId, departmentId)
                .orElseThrow(() -> new DepartmentNotFoundException(locationId, departmentId));

        CategoryEntity categoryEntity = new CategoryEntity();
        categoryEntity.setCategoryId(ServiceUtils.guidGenerator());
        categoryEntity.setCategoryCode(category.getCode());
        categoryEntity.setCategoryDesc(category.getDescription());
        categoryEntity.setDepartment(existingDepartmentRecord);

        CategoryEntity savedCategory = categoryRepository.save(categoryEntity);

        return CategoryDTO.builder()
                .categoryId(savedCategory.getCategoryId())
                .categoryCode(savedCategory.getCategoryCode())
                .categoryDescription(savedCategory.getCategoryDesc())
                .departmentId(savedCategory.getDepartment().getDepartmentId())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryDTO getCategory(String locationId, String departmentId, String categoryId) {
        log.debug("Fetch record from db for locationId: {}, departmentId: {}, categoryId: {}", locationId, departmentId, categoryId);

        CategoryEntity foundCategory = categoryRepository.findByDepartment_DepartmentIdAndCategoryId(departmentId, categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(locationId, departmentId, categoryId));

        return CategoryDTO.builder()
                .categoryId(foundCategory.getCategoryId())
                .categoryCode(foundCategory.getCategoryCode())
                .categoryDescription(foundCategory.getCategoryDesc())
                .departmentId(foundCategory.getDepartment().getDepartmentId())
                .build();
    }

    @Override
    @Transactional
    public CategoryDTO updateCategory(String locationId, String departmentId, String categoryId, Category category) {
        log.debug("Attempt to update locationId: {}, departmentId: {}, categoryId: {}", locationId, departmentId, categoryId);

        CategoryEntity foundCategory = categoryRepository.findByDepartment_DepartmentIdAndCategoryId(departmentId, categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(locationId, departmentId, categoryId));

        foundCategory.setCategoryCode(category.getCode());
        foundCategory.setCategoryDesc(category.getDescription());
        foundCategory.setUpdatedDateTime(new Date());

        return CategoryDTO.builder()
                .categoryId(foundCategory.getCategoryId())
                .categoryCode(foundCategory.getCategoryCode())
                .categoryDescription(foundCategory.getCategoryDesc())
                .departmentId(foundCategory.getDepartment().getDepartmentId())
                .build();
    }

    @Override
    @Transactional
    public void deleteCategory(String locationId, String departmentId, String categoryId) {
        log.debug("Attempt to delete locationId: {}, departmentId: {}, categoryId: {}", locationId, departmentId, categoryId);

        categoryRepository.findByDepartment_DepartmentIdAndCategoryId(departmentId, categoryId)
                .ifPresentOrElse(
                        foundEntity -> categoryRepository.deleteByDepartment_DepartmentIdAndCategoryId(departmentId, categoryId),
                        () -> {
                            throw new CategoryNotFoundException(locationId, departmentId, categoryId);
                        });
    }

    @Override
    public List<CategoryDTO> listCategories(String locationId, String departmentId, Integer page, Integer limit) {
        try {
            Pageable pageable = PageRequest.of(page - 1, limit);
            Page<CategoryEntity> categoryEntities = categoryRepository.findAll(pageable);

            return categoryEntities.getContent()
                    .stream()
                    .map(categoryEntity -> CategoryDTO.builder()
                            .categoryId(categoryEntity.getCategoryId())
                            .categoryCode(categoryEntity.getCategoryCode())
                            .categoryDescription(categoryEntity.getCategoryDesc())
                            .departmentId(categoryEntity.getDepartment().getDepartmentId())
                            .build())
                    .toList();

        } catch (Exception e) {
            log.error("Unable to fetch category records for page: {}, limit: {}", page, limit);
            throw e;
        }
    }
}
