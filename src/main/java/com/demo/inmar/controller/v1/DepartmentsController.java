package com.demo.inmar.controller.v1;

import com.demo.inmar.apis.DepartmentsApi;
import com.demo.inmar.models.Department;
import com.demo.inmar.models.ListDepartments200Response;
import com.demo.inmar.models.dto.DepartmentDTO;
import com.demo.inmar.service.DepartmentsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
public class DepartmentsController implements DepartmentsApi {

    private final DepartmentsService departmentsService;

    public DepartmentsController(DepartmentsService departmentsService) {
        this.departmentsService = departmentsService;
    }

    @Override
    public ResponseEntity<Department> createDepartment(String locationId, Department department) {
        log.info("createDepartment-INIT: locationId: {}, payload: {}", locationId, department);
        DepartmentDTO departmentDTO = departmentsService.createDepartment(locationId, department);
        Department response = new Department()
                .id(departmentDTO.getDepartmentId())
                .code(departmentDTO.getDepartmentCode())
                .description(departmentDTO.getDepartmentDescription());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<Void> deleteDepartment(String locationId, String departmentId) {
        log.info("deleteDepartment-INIT: locationId: {}, departmentId: {}", locationId, departmentId);
        departmentsService.deleteDepartment(locationId, departmentId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Override
    public ResponseEntity<Department> getDepartment(String locationId, String departmentId) {
        log.info("getDepartment-INIT: locationId: {}, departmentId: {}", locationId, departmentId);
        DepartmentDTO departmentDTO = departmentsService.getDepartment(locationId, departmentId);
        Department response = new Department()
                .id(departmentDTO.getDepartmentId())
                .code(departmentDTO.getDepartmentCode())
                .description(departmentDTO.getDepartmentDescription());
        return new ResponseEntity<>(response, HttpStatus.OK);

    }

    @Override
    public ResponseEntity<ListDepartments200Response> listDepartments(String locationId, Integer page, Integer limit) {
        log.info("listLocations-INIT: page: {}, limit: {}", page, limit);
        List<DepartmentDTO> departmentDTOS = departmentsService.listDepartments(page, limit);
        List<Department> departments = departmentDTOS.stream()
                .map(dto -> new Department()
                        .id(dto.getLocationId())
                        .code(dto.getDepartmentCode())
                        .description(dto.getDepartmentDescription())
                )
                .toList();
        ListDepartments200Response response = new ListDepartments200Response()
                .data(departments)
                .page(page)
                .limit(limit);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<Department> updateDepartment(String locationId, String departmentId, Department updateDepartment) {
        log.info("updateDepartment-INIT: locationId: {}, departmentId: {}, updatePayload: {}", locationId, departmentId, updateDepartment);
        DepartmentDTO departmentDTO = departmentsService.updateDepartment(locationId, departmentId, updateDepartment);
        Department updatedResponse = new Department()
                .id(departmentDTO.getDepartmentId())
                .code(departmentDTO.getDepartmentCode())
                .description(departmentDTO.getDepartmentDescription());
        return new ResponseEntity<>(updatedResponse, HttpStatus.OK);
    }

}
