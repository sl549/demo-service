package com.demo.inmar.repository;

import com.demo.inmar.models.entity.SkuEnhanced;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SkuEnhancedRepo extends JpaRepository<SkuEnhanced, Long> {

    List<SkuEnhanced> findAllBylocationAndDepartment(String location, String department);

    List<SkuEnhanced> findAllByLocation(String location);


}
