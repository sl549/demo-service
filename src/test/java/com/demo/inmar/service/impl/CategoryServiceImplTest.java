package com.demo.inmar.service.impl;

import com.demo.inmar.config.ServiceTest;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ServiceTest
class CategoryServiceImplTest {

    @Mock
    CategoryRepository categoryRepository;
    @Mock
    DepartmentsRepository departmentsRepository;
    @Mock
    LocationRepository locationRepository;

    @InjectMocks
    CategoryServiceImpl categoryService;

    @BeforeEach
    void setUp() {
        reset(categoryRepository, departmentsRepository, locationRepository);
    }

    private LocationEntity buildLocation(String locationId) {
        LocationEntity loc = new LocationEntity();
        loc.setLocationId(locationId);
        return loc;
    }

    private DepartmentEntity buildDept(String deptId, LocationEntity location) {
        DepartmentEntity dept = new DepartmentEntity();
        dept.setDepartmentId(deptId);
        dept.setLocation(location);
        return dept;
    }

    private CategoryEntity buildCategory(String categoryId, LocationEntity location, DepartmentEntity dept) {
        CategoryEntity cat = new CategoryEntity();
        cat.setCategoryId(categoryId);
        cat.setCategoryCode("CAT-CODE");
        cat.setCategoryDesc("Test category");
        cat.setDepartment(dept);
        return cat;
    }

    @Nested
    @DisplayName("createCategory")
    class CreateCategory {

        @Test
        @DisplayName("should save entity and return mapped DTO")
        void shouldSaveAndReturnDTO() {
            LocationEntity location = buildLocation("LOC-001");
            DepartmentEntity dept = buildDept("DEPT-001", location);

            Category request = new Category();
            request.setCode("CAT-A");
            request.setDescription("Category A");

            CategoryEntity saved = buildCategory("CAT-0001", location, dept);
            saved.setCategoryCode("CAT-A");
            saved.setCategoryDesc("Category A");

            when(locationRepository.findByLocationId("LOC-001")).thenReturn(Optional.of(location));
            when(departmentsRepository.findByLocation_LocationIdAndDepartmentId("LOC-001", "DEPT-001"))
                    .thenReturn(Optional.of(dept));
            when(categoryRepository.save(any())).thenReturn(saved);

            CategoryDTO result = categoryService.createCategory("LOC-001", "DEPT-001", request);

            assertThat(result.getCategoryId()).isEqualTo("CAT-0001");
            assertThat(result.getCategoryCode()).isEqualTo("CAT-A");
            assertThat(result.getDepartmentId()).isEqualTo("DEPT-001");
            verify(categoryRepository).save(any());
        }

        @Test
        @DisplayName("should throw LocationNotFoundException when location not found")
        void shouldThrowWhenLocationNotFound() {
            when(locationRepository.findByLocationId("INVALID")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> categoryService.createCategory("INVALID", "DEPT-001", new Category()))
                    .isInstanceOf(LocationNotFoundException.class);

            verify(categoryRepository, never()).save(any());
        }

        @Test
        @DisplayName("should throw DepartmentNotFoundException when department not found")
        void shouldThrowWhenDepartmentNotFound() {
            LocationEntity location = buildLocation("LOC-001");
            when(locationRepository.findByLocationId("LOC-001")).thenReturn(Optional.of(location));
            when(departmentsRepository.findByLocation_LocationIdAndDepartmentId("LOC-001", "INVALID"))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> categoryService.createCategory("LOC-001", "INVALID", new Category()))
                    .isInstanceOf(DepartmentNotFoundException.class);

            verify(categoryRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("getCategory")
    class GetCategory {

        @Test
        @DisplayName("should return DTO when category found")
        void shouldReturnDTOWhenFound() {
            LocationEntity location = buildLocation("LOC-001");
            DepartmentEntity dept = buildDept("DEPT-001", location);
            CategoryEntity cat = buildCategory("CAT-001", location, dept);

            when(categoryRepository.findByDepartment_DepartmentIdAndCategoryId("DEPT-001", "CAT-001"))
                    .thenReturn(Optional.of(cat));

            CategoryDTO result = categoryService.getCategory("LOC-001", "DEPT-001", "CAT-001");

            assertThat(result.getCategoryId()).isEqualTo("CAT-001");
            assertThat(result.getDepartmentId()).isEqualTo("DEPT-001");
        }

        @Test
        @DisplayName("should throw CategoryNotFoundException when not found")
        void shouldThrowWhenNotFound() {
            when(categoryRepository.findByDepartment_DepartmentIdAndCategoryId("DEPT-001", "INVALID"))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> categoryService.getCategory("LOC-001", "DEPT-001", "INVALID"))
                    .isInstanceOf(CategoryNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("deleteCategory")
    class DeleteCategory {

        @Test
        @DisplayName("should delete when category exists")
        void shouldDeleteWhenFound() {
            LocationEntity location = buildLocation("LOC-001");
            DepartmentEntity dept = buildDept("DEPT-001", location);
            CategoryEntity cat = buildCategory("CAT-001", location, dept);

            when(categoryRepository.findByDepartment_DepartmentIdAndCategoryId("DEPT-001", "CAT-001"))
                    .thenReturn(Optional.of(cat));

            categoryService.deleteCategory("LOC-001", "DEPT-001", "CAT-001");

            verify(categoryRepository).deleteByDepartment_DepartmentIdAndCategoryId("DEPT-001", "CAT-001");
        }

        @Test
        @DisplayName("should throw CategoryNotFoundException when not found")
        void shouldThrowWhenNotFound() {
            when(categoryRepository.findByDepartment_DepartmentIdAndCategoryId("DEPT-001", "INVALID"))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> categoryService.deleteCategory("LOC-001", "DEPT-001", "INVALID"))
                    .isInstanceOf(CategoryNotFoundException.class);

            verify(categoryRepository, never()).deleteByDepartment_DepartmentIdAndCategoryId(any(), any());
        }
    }

    @Nested
    @DisplayName("listCategories")
    class ListCategories {

        @Test
        @DisplayName("should return mapped DTOs for valid page and limit")
        void shouldReturnMappedDTOs() {
            LocationEntity location = buildLocation("LOC-001");
            DepartmentEntity dept = buildDept("DEPT-001", location);
            CategoryEntity cat1 = buildCategory("CAT-001", location, dept);
            CategoryEntity cat2 = buildCategory("CAT-002", location, dept);

            Page<CategoryEntity> page = new PageImpl<>(List.of(cat1, cat2), PageRequest.of(0, 20), 2);
            when(categoryRepository.findAll(PageRequest.of(0, 20))).thenReturn(page);

            List<CategoryDTO> result = categoryService.listCategories("LOC-001", "DEPT-001", 1, 20);

            assertThat(result).hasSize(2);
            assertThat(result.get(0).getCategoryId()).isEqualTo("CAT-001");
            assertThat(result.get(1).getCategoryId()).isEqualTo("CAT-002");
        }

        @Test
        @DisplayName("should return empty list when no categories exist")
        void shouldReturnEmptyList() {
            Page<CategoryEntity> emptyPage = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 20), 0);
            when(categoryRepository.findAll(any(Pageable.class))).thenReturn(emptyPage);

            List<CategoryDTO> result = categoryService.listCategories("LOC-001", "DEPT-001", 1, 20);

            assertThat(result).isEmpty();
        }
    }
}
