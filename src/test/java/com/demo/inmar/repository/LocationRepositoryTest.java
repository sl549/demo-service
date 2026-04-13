package com.demo.inmar.repository;

import com.demo.inmar.config.RepositoryTest;
import com.demo.inmar.models.entity.LocationEntity;
import com.demo.inmar.utils.ServiceUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

@RepositoryTest
@Slf4j
public class LocationRepositoryTest {

    @Autowired
    LocationRepository locationRepository;

    @Test
    @DisplayName("Create Location in DB")
    void createLocationTest() {
        String locationUUID = ServiceUtils.guidGenerator();
        LocationEntity location = new LocationEntity(null, locationUUID, "PERIMETER", "PERIMETER Description", null);
        locationRepository.save(location);

        Optional<LocationEntity> locationFoundUsingUUID = locationRepository.findByLocationId(locationUUID);
        assertThat(locationFoundUsingUUID).isPresent();
        assertEquals(locationFoundUsingUUID.get().getLocationCode(), location.getLocationCode());

    }

    @Test
    @DisplayName("Get Location from DB")
    void getLocationFromDBTest() {
        String locationUUID = ServiceUtils.guidGenerator();
        LocationEntity location = new LocationEntity(null, locationUUID, "PERIMETER", "PERIMETER Description", null);
        locationRepository.save(location);

        Optional<LocationEntity> locationFoundUsingUUID = locationRepository.findByLocationId(locationUUID);
        assertThat(locationFoundUsingUUID).isPresent();
        assertEquals(locationFoundUsingUUID.get().getLocationCode(), location.getLocationCode());

    }

    @Test
    @DisplayName("Update Location in DB")
    void updateLocationInDBTest() {
        String locationUUID = ServiceUtils.guidGenerator();
        LocationEntity location = new LocationEntity(null, locationUUID, "PERIMETER", "PERIMETER Description", null);
        locationRepository.save(location);

        Optional<LocationEntity> locationFoundUsingUUID = locationRepository.findByLocationId(locationUUID);
        assertThat(locationFoundUsingUUID).isPresent();

        LocationEntity toUpdate = locationFoundUsingUUID.get();
        toUpdate.setLocationCode("PERIMETER_UPDATED");
        toUpdate.setLocationDescription("Updated PERIMETER Description");

        Optional<LocationEntity> locationFoundUsingUUIDUpdated = locationRepository.findByLocationId(locationUUID);
        assertThat(locationFoundUsingUUIDUpdated).isPresent();
        assertEquals("PERIMETER_UPDATED", locationFoundUsingUUIDUpdated.get().getLocationCode());


    }

    @Test
    @DisplayName("Find all locations")
    void fetchAllRecordsWithPaginationTest() {

        String guid_1 = ServiceUtils.guidGenerator();
        String guid_2 = ServiceUtils.guidGenerator();
        String guid_3 = ServiceUtils.guidGenerator();

        locationRepository.save(new LocationEntity(null, guid_1, "PERIMETER", "PERIMETER DESC", null));
        locationRepository.save(new LocationEntity(null, guid_2, "CENTER", "CENTER DESC", null));
        locationRepository.save(new LocationEntity(null, guid_3, "WEST", "WEST DESC", null));

        Pageable pageable = PageRequest.of(0, 10);
        Page<LocationEntity> page = locationRepository.findAll(pageable);

        assertTrue(page.hasContent());
        assertNotNull(page.getContent());
        assertEquals(3, page.getContent().size());
    }


}
