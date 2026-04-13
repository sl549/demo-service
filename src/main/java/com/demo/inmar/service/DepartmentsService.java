package com.demo.inmar.service;

import com.demo.inmar.models.Department;
import com.demo.inmar.models.dto.DepartmentDTO;

import java.util.List;

public interface DepartmentsService {

    DepartmentDTO createDepartment(String locationId, Department department);

    DepartmentDTO getDepartment(String locationId, String departmentId);

    DepartmentDTO updateDepartment(String locationId, String departmentId, Department department);

    void deleteDepartment(String locationId, String departmentId);

    List<DepartmentDTO> listDepartments(Integer page, Integer limit);

}
