package com.demo.inmar.controller.v1;

import com.demo.inmar.config.ControllerTest;
import com.demo.inmar.exceptions.LocationNotFoundException;
import com.demo.inmar.models.dto.LocationDTO;
import com.demo.inmar.security.JwtAuthEntryPoint;
import com.demo.inmar.security.JwtUtil;
import com.demo.inmar.security.UserDetailsServiceImpl;
import com.demo.inmar.service.LocationsService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@ControllerTest(controllers = LocationsController.class)
@WithMockUser
class LocationsControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    LocationsService locationsService;

    @MockitoBean
    JwtUtil jwtUtil;

    @MockitoBean
    UserDetailsServiceImpl userDetailsService;

    @MockitoBean
    JwtAuthEntryPoint jwtAuthEntryPoint;

    @Nested
    @DisplayName("POST /api/v1/location")
    class CreateLocation {

        @Test
        @DisplayName("should return 201 with created location")
        void shouldReturn201OnCreate() throws Exception {
            LocationDTO dto = LocationDTO.builder()
                    .locationId("LOC-001")
                    .locationCode("WEST")
                    .locationDescription("West warehouse")
                    .build();

            when(locationsService.createLocation(any())).thenReturn(dto);

            String requestBody = """
                    {
                      "code": "WEST",
                      "description": "West warehouse"
                    }
                    """;

            mockMvc.perform(post("/api/v1/location")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value("LOC-001"))
                    .andExpect(jsonPath("$.code").value("WEST"))
                    .andExpect(jsonPath("$.description").value("West warehouse"));
        }

        @Test
        @DisplayName("should return 400 when request body is missing")
        void shouldReturn400WhenBodyMissing() throws Exception {
            mockMvc.perform(post("/api/v1/location")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("GET /api/v1/location/{locationId}")
    class GetLocation {

        @Test
        @DisplayName("should return 200 with location when found")
        void shouldReturn200WhenFound() throws Exception {
            LocationDTO dto = LocationDTO.builder()
                    .locationId("LOC-001")
                    .locationCode("WEST")
                    .locationDescription("West warehouse")
                    .build();

            when(locationsService.getLocation("LOC-001")).thenReturn(dto);

            mockMvc.perform(get("/api/v1/location/LOC-001"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value("WEST"))
                    .andExpect(jsonPath("$.description").value("West warehouse"));
        }

        @Test
        @DisplayName("should return 404 when location not found")
        void shouldReturn404WhenNotFound() throws Exception {
            when(locationsService.getLocation("INVALID"))
                    .thenThrow(new LocationNotFoundException("INVALID"));

            mockMvc.perform(get("/api/v1/location/INVALID"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("PUT /api/v1/location/{locationId}")
    class UpdateLocation {

        @Test
        @DisplayName("should return 200 with updated location")
        void shouldReturn200OnUpdate() throws Exception {
            LocationDTO dto = LocationDTO.builder()
                    .locationId("LOC-001")
                    .locationCode("EAST")
                    .locationDescription("East warehouse")
                    .build();

            when(locationsService.updateLocation(eq("LOC-001"), any()))
                    .thenReturn(dto);

            String requestBody = """
                    {
                      "code": "EAST",
                      "description": "East warehouse"
                    }
                    """;

            mockMvc.perform(put("/api/v1/location/LOC-001")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value("LOC-001"))
                    .andExpect(jsonPath("$.code").value("EAST"))
                    .andExpect(jsonPath("$.description").value("East warehouse"));
        }

        @Test
        @DisplayName("should return 404 when location not found")
        void shouldReturn404WhenNotFound() throws Exception {
            when(locationsService.updateLocation(eq("INVALID"), any()))
                    .thenThrow(new LocationNotFoundException("INVALID"));

            String requestBody = """
                    {
                      "code": "EAST",
                      "description": "East warehouse"
                    }
                    """;

            mockMvc.perform(put("/api/v1/location/INVALID")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("DELETE /api/v1/location/{locationId}")
    class DeleteLocation {

        @Test
        @DisplayName("should return 204 on successful delete")
        void shouldReturn204OnDelete() throws Exception {
            doNothing().when(locationsService).deleteLocation("LOC-001");

            mockMvc.perform(delete("/api/v1/location/LOC-001"))
                    .andExpect(status().isNoContent());

            verify(locationsService, times(1)).deleteLocation("LOC-001");
        }

        @Test
        @DisplayName("should return 404 when location not found")
        void shouldReturn404WhenNotFound() throws Exception {
            doThrow(new LocationNotFoundException("INVALID"))
                    .when(locationsService).deleteLocation("INVALID");

            mockMvc.perform(delete("/api/v1/location/INVALID"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("GET /api/v1/location")
    class ListLocations {

        @Test
        @DisplayName("should return 200 with paginated locations")
        void shouldReturn200WithLocations() throws Exception {
            List<LocationDTO> dtos = List.of(
                    LocationDTO.builder()
                            .locationId("LOC-001")
                            .locationCode("WEST")
                            .locationDescription("West warehouse")
                            .build(),
                    LocationDTO.builder()
                            .locationId("LOC-002")
                            .locationCode("EAST")
                            .locationDescription("East warehouse")
                            .build()
            );

            when(locationsService.listLocations(1, 20)).thenReturn(dtos);

            mockMvc.perform(get("/api/v1/location")
                            .param("page", "1")
                            .param("limit", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.length()").value(2))
                    .andExpect(jsonPath("$.page").value(1))
                    .andExpect(jsonPath("$.limit").value(20))
                    .andExpect(jsonPath("$.data[0].id").value("LOC-001"))
                    .andExpect(jsonPath("$.data[1].id").value("LOC-002"));
        }

        @Test
        @DisplayName("should return 200 with empty list when no locations exist")
        void shouldReturn200WithEmptyList() throws Exception {
            when(locationsService.listLocations(1, 20)).thenReturn(List.of());

            mockMvc.perform(get("/api/v1/location")
                            .param("page", "1")
                            .param("limit", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.length()").value(0));
        }
    }
}