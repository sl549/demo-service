package com.demo.inmar.service.impl;

import com.demo.inmar.exceptions.DepartmentNotFoundException;
import com.demo.inmar.exceptions.LocationNotFoundException;
import com.demo.inmar.models.Department;
import com.demo.inmar.models.dto.DepartmentDTO;
import com.demo.inmar.models.entity.DepartmentEntity;
import com.demo.inmar.models.entity.LocationEntity;
import com.demo.inmar.repository.DepartmentsRepository;
import com.demo.inmar.repository.LocationRepository;
import com.demo.inmar.service.DepartmentsService;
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
public class DepartmentsServiceImpl implements DepartmentsService {

    private final DepartmentsRepository departmentsRepository;
    private final LocationRepository locationRepository;

    public DepartmentsServiceImpl(DepartmentsRepository departmentsRepository, LocationRepository locationRepository) {
        this.departmentsRepository = departmentsRepository;
        this.locationRepository = locationRepository;
    }

    @Override
    @Transactional
    public DepartmentDTO createDepartment(String locationId, Department department) {
        log.debug("Attempt to make database entry for department locationId: {}", locationId);

        LocationEntity existingLocationRecord = locationRepository.findByLocationId(locationId)
                .orElseThrow(() -> new LocationNotFoundException(locationId));

        DepartmentEntity departmentEntity = new DepartmentEntity();

        departmentEntity.setDepartmentId(ServiceUtils.guidGenerator());
        departmentEntity.setDepartmentCode(department.getCode());
        departmentEntity.setDepartmentDesc(department.getDescription());
        departmentEntity.setLocation(existingLocationRecord);

        DepartmentEntity savedDept = departmentsRepository.save(departmentEntity);

        return DepartmentDTO.builder()
                .departmentId(savedDept.getDepartmentId())
                .departmentCode(savedDept.getDepartmentCode())
                .departmentDescription(savedDept.getDepartmentDesc())
                .locationId(savedDept.getLocation().getLocationId())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentDTO getDepartment(String locationId, String departmentId) {
        log.info("Fetch record from db for locationId: {}, departmentId: {}", locationId, departmentId);
        DepartmentEntity foundDepartment = departmentsRepository.findByLocation_LocationIdAndDepartmentId(locationId, departmentId)
                .orElseThrow(() -> new DepartmentNotFoundException(locationId, departmentId));

        return DepartmentDTO.builder()
                .departmentId(foundDepartment.getDepartmentId())
                .departmentCode(foundDepartment.getDepartmentCode())
                .departmentDescription(foundDepartment.getDepartmentDesc())
                .locationId(foundDepartment.getLocation().getLocationId())
                .build();
    }

    @Override
    @Transactional
    public DepartmentDTO updateDepartment(String locationId, String departmentId, Department updateDepartment) {
        log.debug("Attempt to make update locationId: {}, departmentId: {}", locationId, departmentId);

        DepartmentEntity foundDepartment = departmentsRepository.findByLocation_LocationIdAndDepartmentId(locationId, departmentId)
                .orElseThrow(() -> new DepartmentNotFoundException(locationId, departmentId));

        foundDepartment.setDepartmentCode(updateDepartment.getCode());
        foundDepartment.setDepartmentDesc(updateDepartment.getDescription());
        foundDepartment.setLocation(foundDepartment.getLocation());
        foundDepartment.setUpdatedDateTime(new Date());

        return DepartmentDTO.builder()
                .departmentId(foundDepartment.getDepartmentId())
                .departmentCode(foundDepartment.getDepartmentCode())
                .departmentDescription(foundDepartment.getDepartmentDesc())
                .locationId(foundDepartment.getLocation().getLocationId())
                .build();
    }

    @Override
    public void deleteDepartment(String locationId, String departmentId) {
        log.debug("Attempt to delete locationId: {}, departmentId: {}", locationId, departmentId);
        departmentsRepository.findByLocation_LocationIdAndDepartmentId(locationId, departmentId)
                .ifPresentOrElse(foundEntity -> departmentsRepository.deleteByLocation_LocationIdAndDepartmentId(locationId, departmentId),
                        () -> {
                            throw new DepartmentNotFoundException(locationId, departmentId);
                        });
    }


    @Override
    public List<DepartmentDTO> listDepartments(Integer page, Integer limit) {
        try {
            Pageable pageable = PageRequest.of(page - 1, limit);
            Page<DepartmentEntity> departmentEntities = departmentsRepository.findAll(pageable);

            return departmentEntities.getContent()
                    .stream()
                    .map(departmentEntity -> DepartmentDTO.builder()
                            .departmentId(departmentEntity.getDepartmentId())
                            .departmentCode(departmentEntity.getDepartmentCode())
                            .departmentDescription(departmentEntity.getDepartmentDesc())
                            .locationId(departmentEntity.getLocation().getLocationId())
                            .build())
                    .toList();

        } catch (Exception e) {
            log.error("Unable to fetch departments records for page: {}, limit: {}", page, limit);
            throw e;
        }
    }

}



