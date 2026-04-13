package com.demo.inmar.service.impl;

import com.demo.inmar.config.ServiceTest;
import com.demo.inmar.exceptions.LocationNotFoundException;
import com.demo.inmar.models.Location;
import com.demo.inmar.models.dto.LocationDTO;
import com.demo.inmar.models.entity.LocationEntity;
import com.demo.inmar.repository.LocationRepository;
import org.junit.jupiter.api.*;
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
@TestMethodOrder(MethodOrderer.DisplayName.class)
class LocationsServiceImplTest {

    @Mock
    private LocationRepository locationRepository;

    @InjectMocks
    private LocationsServiceImpl locationService;

    @BeforeEach
    void setUp() {
        reset(locationRepository);

    }


    @Nested
    @DisplayName("createLocation")
    class CreateLocation {

        @Test
        @DisplayName("should save entity and return mapped DTO")
        void shouldSaveAndReturnDTO() {
            Location request = new Location();
            request.setCode("WEST");
            request.setDescription("West warehouse");

            LocationEntity savedEntity = new LocationEntity();
            savedEntity.setLocationId("LOC-0000000001");
            savedEntity.setLocationCode("WEST");
            savedEntity.setLocationDescription("West warehouse");

            when(locationRepository.save(any(LocationEntity.class)))
                    .thenReturn(savedEntity);

            LocationDTO result = locationService.createLocation(request);

            assertThat(result.getLocationId()).isEqualTo("LOC-0000000001");
            assertThat(result.getLocationCode()).isEqualTo("WEST");
            assertThat(result.getLocationDescription()).isEqualTo("West warehouse");
            verify(locationRepository, times(1)).save(any(LocationEntity.class));
        }

        @Test
        @DisplayName("should generate a locationId before saving")
        void shouldGenerateLocationId() {
            Location request = new Location();
            request.setCode("EAST");
            request.setDescription("East warehouse");

            when(locationRepository.save(any(LocationEntity.class)))
                    .thenAnswer(invocation -> {
                        LocationEntity entity = invocation.getArgument(0);
                        assertThat(entity.getLocationId()).isNotNull();
                        assertThat(entity.getLocationId()).hasSize(20);
                        return entity;
                    });
            locationService.createLocation(request);
        }
    }

    @Nested
    @DisplayName("getLocation")
    class GetLocation {

        @Test
        @DisplayName("should return DTO when location found")
        void shouldReturnDTOWhenFound() {
            LocationEntity entity = new LocationEntity();
            entity.setLocationId("LOC-001");
            entity.setLocationCode("WEST");
            entity.setLocationDescription("West warehouse");

            when(locationRepository.findByLocationId("LOC-001"))
                    .thenReturn(Optional.of(entity));

            LocationDTO result = locationService.getLocation("LOC-001");

            assertThat(result.getLocationId()).isEqualTo("LOC-001");
            assertThat(result.getLocationCode()).isEqualTo("WEST");
            assertThat(result.getLocationDescription()).isEqualTo("West warehouse");
        }

        @Test
        @DisplayName("should throw LocationNotFoundException when not found")
        void shouldThrowWhenNotFound() {
            when(locationRepository.findByLocationId("INVALID"))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> locationService.getLocation("INVALID"))
                    .isInstanceOf(LocationNotFoundException.class)
                    .hasMessageContaining("INVALID");
        }
    }


    @Nested
    @DisplayName("updateLocation")
    class UpdateLocation {

        @Test
        @DisplayName("should update fields and return updated DTO")
        void shouldUpdateAndReturnDTO() {
            LocationEntity existingEntity = new LocationEntity();
            existingEntity.setLocationId("LOC-001");
            existingEntity.setLocationCode("WEST");
            existingEntity.setLocationDescription("Old description");

            Location updateRequest = new Location();
            updateRequest.setCode("WEST-UPDATED");
            updateRequest.setDescription("New description");

            when(locationRepository.findByLocationId("LOC-001"))
                    .thenReturn(Optional.of(existingEntity));

            LocationDTO result = locationService.updateLocation("LOC-001", updateRequest);

            assertThat(result.getLocationCode()).isEqualTo("WEST-UPDATED");
            assertThat(result.getLocationDescription()).isEqualTo("New description");
            assertThat(result.getLocationId()).isEqualTo("LOC-001");
        }

        @Test
        @DisplayName("should throw LocationNotFoundException when location not found")
        void shouldThrowWhenNotFound() {
            Location updateRequest = new Location();
            updateRequest.setCode("WEST");
            updateRequest.setDescription("Some description");

            when(locationRepository.findByLocationId("INVALID"))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> locationService.updateLocation("INVALID", updateRequest))
                    .isInstanceOf(LocationNotFoundException.class)
                    .hasMessageContaining("INVALID");
        }

        @Test
        @DisplayName("should not call save explicitly — relies on @Transactional")
        void shouldNotCallSaveExplicitly() {
            LocationEntity existingEntity = new LocationEntity();
            existingEntity.setLocationId("LOC-001");
            existingEntity.setLocationCode("WEST");
            existingEntity.setLocationDescription("Old description");

            Location updateRequest = new Location();
            updateRequest.setCode("EAST");
            updateRequest.setDescription("New description");

            when(locationRepository.findByLocationId("LOC-001"))
                    .thenReturn(Optional.of(existingEntity));

            locationService.updateLocation("LOC-001", updateRequest);

            verify(locationRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("deleteLocation")
    class DeleteLocation {

        @Test
        @DisplayName("should delete when location exists")
        void shouldDeleteWhenFound() {
            LocationEntity entity = new LocationEntity();
            entity.setLocationId("LOC-001");

            when(locationRepository.findByLocationId("LOC-001"))
                    .thenReturn(Optional.of(entity));

            locationService.deleteLocation("LOC-001");

            verify(locationRepository, times(1)).deleteByLocationId("LOC-001");
        }

        @Test
        @DisplayName("should throw LocationNotFoundException when not found")
        void shouldThrowWhenNotFound() {
            when(locationRepository.findByLocationId("INVALID"))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> locationService.deleteLocation("INVALID"))
                    .isInstanceOf(LocationNotFoundException.class)
                    .hasMessageContaining("INVALID");

            verify(locationRepository, never()).deleteByLocationId(any());
        }
    }

    @Nested
    @DisplayName("listLocations")
    class ListLocations {

        @Test
        @DisplayName("should return mapped DTOs for valid page and limit")
        void shouldReturnMappedDTOs() {
            LocationEntity entity1 = new LocationEntity();
            entity1.setLocationId("LOC-001");
            entity1.setLocationCode("WEST");
            entity1.setLocationDescription("West warehouse");

            LocationEntity entity2 = new LocationEntity();
            entity2.setLocationId("LOC-002");
            entity2.setLocationCode("EAST");
            entity2.setLocationDescription("East warehouse");

            Page<LocationEntity> mockPage = new PageImpl<>(
                    List.of(entity1, entity2),
                    PageRequest.of(0, 20),
                    2
            );

            when(locationRepository.findAll(PageRequest.of(0, 20)))
                    .thenReturn(mockPage);

            List<LocationDTO> result = locationService.listLocations(1, 20);

            assertThat(result).hasSize(2);
            assertThat(result.get(0).getLocationId()).isEqualTo("LOC-001");
            assertThat(result.get(1).getLocationId()).isEqualTo("LOC-002");
        }

        @Test
        @DisplayName("should return empty list when no records exist")
        void shouldReturnEmptyList() {
            Page<LocationEntity> emptyPage = new PageImpl<>(
                    Collections.emptyList(),
                    PageRequest.of(0, 20),
                    0
            );

            when(locationRepository.findAll(any(Pageable.class)))
                    .thenReturn(emptyPage);

            List<LocationDTO> result = locationService.listLocations(1, 20);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("should convert page param from 1-indexed to 0-indexed")
        void shouldConvertPageIndex() {
            Page<LocationEntity> mockPage = new PageImpl<>(
                    List.of(),
                    PageRequest.of(1, 20),
                    0
            );

            // page=2 from caller should become PageRequest.of(1, 20) internally
            when(locationRepository.findAll(any(Pageable.class)))
                    .thenReturn(mockPage);

            List<LocationDTO> result = locationService.listLocations(2, 20);

            assertThat(result).isEmpty();
            verify(locationRepository).findAll(PageRequest.of(1, 20));
        }
    }
}