package com.demo.inmar.repository;

import com.demo.inmar.models.entity.LocationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LocationRepository extends JpaRepository<LocationEntity, Long> {

    Optional<LocationEntity> findByLocationId(String locationId);

    void deleteByLocationId(String locationId);
}
