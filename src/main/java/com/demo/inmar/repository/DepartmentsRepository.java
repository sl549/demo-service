package com.demo.inmar.repository;

import com.demo.inmar.models.entity.DepartmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DepartmentsRepository extends JpaRepository<DepartmentEntity, Long> {

    Optional<DepartmentEntity> findByDepartmentId(String departmentId);

    Optional<DepartmentEntity> findByLocation_LocationIdAndDepartmentId(String locationId, String departmentId);

    void deleteByDepartmentId(String departmentId);

    void deleteByLocation_LocationIdAndDepartmentId(String locationId, String departmentId);
}
