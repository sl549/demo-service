package com.demo.inmar.service.impl;

import com.demo.inmar.config.ServiceTest;
import com.demo.inmar.exceptions.DepartmentNotFoundException;
import com.demo.inmar.exceptions.LocationNotFoundException;
import com.demo.inmar.models.Department;
import com.demo.inmar.models.dto.DepartmentDTO;
import com.demo.inmar.models.entity.DepartmentEntity;
import com.demo.inmar.models.entity.LocationEntity;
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
class DepartmentsServiceImplTest {

    @Mock
    DepartmentsRepository departmentsRepository;

    @Mock
    LocationRepository locationRepository;

    @InjectMocks
    DepartmentsServiceImpl departmentsService;

    @BeforeEach
    void setUp() {
        reset(departmentsRepository, locationRepository);
    }

    private LocationEntity buildLocation(String locationId) {
        LocationEntity loc = new LocationEntity();
        loc.setLocationId(locationId);
        loc.setLocationCode("LOC-CODE");
        return loc;
    }

    private DepartmentEntity buildDept(String deptId, LocationEntity location) {
        DepartmentEntity dept = new DepartmentEntity();
        dept.setDepartmentId(deptId);
        dept.setDepartmentCode("DEPT-CODE");
        dept.setDepartmentDesc("Test dept");
        dept.setLocation(location);
        return dept;
    }

    @Nested
    @DisplayName("createDepartment")
    class CreateDepartment {

        @Test
        @DisplayName("should save entity and return mapped DTO")
        void shouldSaveAndReturnDTO() {
            LocationEntity location = buildLocation("LOC-001");
            Department request = new Department();
            request.setCode("DEPT-A");
            request.setDescription("Department A");

            DepartmentEntity saved = buildDept("DEPT-0001", location);
            saved.setDepartmentCode("DEPT-A");
            saved.setDepartmentDesc("Department A");

            when(locationRepository.findByLocationId("LOC-001")).thenReturn(Optional.of(location));
            when(departmentsRepository.save(any())).thenReturn(saved);

            DepartmentDTO result = departmentsService.createDepartment("LOC-001", request);

            assertThat(result.getDepartmentId()).isEqualTo("DEPT-0001");
            assertThat(result.getDepartmentCode()).isEqualTo("DEPT-A");
            assertThat(result.getLocationId()).isEqualTo("LOC-001");
            verify(departmentsRepository).save(any());
        }

        @Test
        @DisplayName("should throw LocationNotFoundException when location not found")
        void shouldThrowWhenLocationNotFound() {
            when(locationRepository.findByLocationId("INVALID")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> departmentsService.createDepartment("INVALID", new Department()))
                    .isInstanceOf(LocationNotFoundException.class);

            verify(departmentsRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("getDepartment")
    class GetDepartment {

        @Test
        @DisplayName("should return DTO when department found")
        void shouldReturnDTOWhenFound() {
            LocationEntity location = buildLocation("LOC-001");
            DepartmentEntity dept = buildDept("DEPT-001", location);

            when(departmentsRepository.findByLocation_LocationIdAndDepartmentId("LOC-001", "DEPT-001"))
                    .thenReturn(Optional.of(dept));

            DepartmentDTO result = departmentsService.getDepartment("LOC-001", "DEPT-001");

            assertThat(result.getDepartmentId()).isEqualTo("DEPT-001");
            assertThat(result.getLocationId()).isEqualTo("LOC-001");
        }

        @Test
        @DisplayName("should throw DepartmentNotFoundException when not found")
        void shouldThrowWhenNotFound() {
            when(departmentsRepository.findByLocation_LocationIdAndDepartmentId("LOC-001", "INVALID"))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> departmentsService.getDepartment("LOC-001", "INVALID"))
                    .isInstanceOf(DepartmentNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("updateDepartment")
    class UpdateDepartment {

        @Test
        @DisplayName("should update fields and return updated DTO")
        void shouldUpdateAndReturnDTO() {
            LocationEntity location = buildLocation("LOC-001");
            DepartmentEntity existing = buildDept("DEPT-001", location);

            Department update = new Department();
            update.setCode("DEPT-UPDATED");
            update.setDescription("Updated description");

            when(departmentsRepository.findByLocation_LocationIdAndDepartmentId("LOC-001", "DEPT-001"))
                    .thenReturn(Optional.of(existing));

            DepartmentDTO result = departmentsService.updateDepartment("LOC-001", "DEPT-001", update);

            assertThat(result.getDepartmentCode()).isEqualTo("DEPT-UPDATED");
            assertThat(result.getDepartmentDescription()).isEqualTo("Updated description");
            verify(departmentsRepository, never()).save(any());
        }

        @Test
        @DisplayName("should throw DepartmentNotFoundException when not found")
        void shouldThrowWhenNotFound() {
            when(departmentsRepository.findByLocation_LocationIdAndDepartmentId("LOC-001", "INVALID"))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> departmentsService.updateDepartment("LOC-001", "INVALID", new Department()))
                    .isInstanceOf(DepartmentNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("deleteDepartment")
    class DeleteDepartment {

        @Test
        @DisplayName("should delete when department exists")
        void shouldDeleteWhenFound() {
            LocationEntity location = buildLocation("LOC-001");
            DepartmentEntity dept = buildDept("DEPT-001", location);

            when(departmentsRepository.findByLocation_LocationIdAndDepartmentId("LOC-001", "DEPT-001"))
                    .thenReturn(Optional.of(dept));

            departmentsService.deleteDepartment("LOC-001", "DEPT-001");

            verify(departmentsRepository).deleteByLocation_LocationIdAndDepartmentId("LOC-001", "DEPT-001");
        }

        @Test
        @DisplayName("should throw DepartmentNotFoundException when not found")
        void shouldThrowWhenNotFound() {
            when(departmentsRepository.findByLocation_LocationIdAndDepartmentId("LOC-001", "INVALID"))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> departmentsService.deleteDepartment("LOC-001", "INVALID"))
                    .isInstanceOf(DepartmentNotFoundException.class);

            verify(departmentsRepository, never()).deleteByLocation_LocationIdAndDepartmentId(any(), any());
        }
    }

    @Nested
    @DisplayName("listDepartments")
    class ListDepartments {

        @Test
        @DisplayName("should return mapped DTOs for valid page and limit")
        void shouldReturnMappedDTOs() {
            LocationEntity location = buildLocation("LOC-001");
            DepartmentEntity dept1 = buildDept("DEPT-001", location);
            DepartmentEntity dept2 = buildDept("DEPT-002", location);

            Page<DepartmentEntity> page = new PageImpl<>(List.of(dept1, dept2), PageRequest.of(0, 20), 2);
            when(departmentsRepository.findAll(PageRequest.of(0, 20))).thenReturn(page);

            List<DepartmentDTO> result = departmentsService.listDepartments(1, 20);

            assertThat(result).hasSize(2);
            assertThat(result.get(0).getDepartmentId()).isEqualTo("DEPT-001");
            assertThat(result.get(1).getDepartmentId()).isEqualTo("DEPT-002");
        }

        @Test
        @DisplayName("should return empty list when no departments exist")
        void shouldReturnEmptyList() {
            Page<DepartmentEntity> emptyPage = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 20), 0);
            when(departmentsRepository.findAll(any(Pageable.class))).thenReturn(emptyPage);

            List<DepartmentDTO> result = departmentsService.listDepartments(1, 20);

            assertThat(result).isEmpty();
        }
    }
}
