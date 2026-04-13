package com.demo.inmar.controller.v1;

import com.demo.inmar.config.ControllerTest;
import com.demo.inmar.exceptions.DepartmentNotFoundException;
import com.demo.inmar.exceptions.LocationNotFoundException;
import com.demo.inmar.models.dto.DepartmentDTO;
import com.demo.inmar.security.JwtAuthEntryPoint;
import com.demo.inmar.security.JwtUtil;
import com.demo.inmar.security.UserDetailsServiceImpl;
import com.demo.inmar.service.DepartmentsService;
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

@ControllerTest(controllers = DepartmentsController.class)
@WithMockUser
class DepartmentsControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    DepartmentsService departmentsService;

    @MockitoBean
    JwtUtil jwtUtil;

    @MockitoBean
    UserDetailsServiceImpl userDetailsService;

    @MockitoBean
    JwtAuthEntryPoint jwtAuthEntryPoint;

    @Nested
    @DisplayName("POST /api/v1/location/{locationId}/department")
    class CreateDepartment {

        @Test
        @DisplayName("should return 201 with created department")
        void shouldReturn201OnCreate() throws Exception {
            DepartmentDTO dto = DepartmentDTO.builder()
                    .departmentId("DEPT-001")
                    .departmentCode("WEST-DEPT")
                    .departmentDescription("West department")
                    .locationId("LOC-001")
                    .build();

            when(departmentsService.createDepartment(eq("LOC-001"), any())).thenReturn(dto);

            mockMvc.perform(post("/api/v1/location/LOC-001/department")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    { "code": "WEST-DEPT", "description": "West department" }
                                    """))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value("DEPT-001"))
                    .andExpect(jsonPath("$.code").value("WEST-DEPT"));
        }

        @Test
        @DisplayName("should return 404 when location not found")
        void shouldReturn404WhenLocationNotFound() throws Exception {
            when(departmentsService.createDepartment(eq("INVALID"), any()))
                    .thenThrow(new LocationNotFoundException("INVALID"));

            mockMvc.perform(post("/api/v1/location/INVALID/department")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    { "code": "DEPT", "description": "desc" }
                                    """))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("should return 400 when body is missing")
        void shouldReturn400WhenBodyMissing() throws Exception {
            mockMvc.perform(post("/api/v1/location/LOC-001/department")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("GET /api/v1/location/{locationId}/department/{departmentId}")
    class GetDepartment {

        @Test
        @DisplayName("should return 200 with department when found")
        void shouldReturn200WhenFound() throws Exception {
            DepartmentDTO dto = DepartmentDTO.builder()
                    .departmentId("DEPT-001")
                    .departmentCode("WEST-DEPT")
                    .departmentDescription("West department")
                    .locationId("LOC-001")
                    .build();

            when(departmentsService.getDepartment("LOC-001", "DEPT-001")).thenReturn(dto);

            mockMvc.perform(get("/api/v1/location/LOC-001/department/DEPT-001"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value("DEPT-001"))
                    .andExpect(jsonPath("$.code").value("WEST-DEPT"));
        }

        @Test
        @DisplayName("should return 404 when department not found")
        void shouldReturn404WhenNotFound() throws Exception {
            when(departmentsService.getDepartment("LOC-001", "INVALID"))
                    .thenThrow(new DepartmentNotFoundException("LOC-001", "INVALID"));

            mockMvc.perform(get("/api/v1/location/LOC-001/department/INVALID"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("PUT /api/v1/location/{locationId}/department/{departmentId}")
    class UpdateDepartment {

        @Test
        @DisplayName("should return 200 with updated department")
        void shouldReturn200OnUpdate() throws Exception {
            DepartmentDTO dto = DepartmentDTO.builder()
                    .departmentId("DEPT-001")
                    .departmentCode("EAST-DEPT")
                    .departmentDescription("East department")
                    .locationId("LOC-001")
                    .build();

            when(departmentsService.updateDepartment(eq("LOC-001"), eq("DEPT-001"), any())).thenReturn(dto);

            mockMvc.perform(put("/api/v1/location/LOC-001/department/DEPT-001")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    { "code": "EAST-DEPT", "description": "East department" }
                                    """))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value("EAST-DEPT"));
        }

        @Test
        @DisplayName("should return 404 when department not found")
        void shouldReturn404WhenNotFound() throws Exception {
            when(departmentsService.updateDepartment(eq("LOC-001"), eq("INVALID"), any()))
                    .thenThrow(new DepartmentNotFoundException("LOC-001", "INVALID"));

            mockMvc.perform(put("/api/v1/location/LOC-001/department/INVALID")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    { "code": "X", "description": "y" }
                                    """))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("DELETE /api/v1/location/{locationId}/department/{departmentId}")
    class DeleteDepartment {

        @Test
        @DisplayName("should return 204 on successful delete")
        void shouldReturn204OnDelete() throws Exception {
            doNothing().when(departmentsService).deleteDepartment("LOC-001", "DEPT-001");

            mockMvc.perform(delete("/api/v1/location/LOC-001/department/DEPT-001"))
                    .andExpect(status().isNoContent());

            verify(departmentsService).deleteDepartment("LOC-001", "DEPT-001");
        }

        @Test
        @DisplayName("should return 404 when department not found")
        void shouldReturn404WhenNotFound() throws Exception {
            doThrow(new DepartmentNotFoundException("LOC-001", "INVALID"))
                    .when(departmentsService).deleteDepartment("LOC-001", "INVALID");

            mockMvc.perform(delete("/api/v1/location/LOC-001/department/INVALID"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("GET /api/v1/location/{locationId}/department")
    class ListDepartments {

        @Test
        @DisplayName("should return 200 with paginated departments")
        void shouldReturn200WithDepartments() throws Exception {
            List<DepartmentDTO> dtos = List.of(
                    DepartmentDTO.builder().departmentId("DEPT-001").departmentCode("A").departmentDescription("Dept A").locationId("LOC-001").build(),
                    DepartmentDTO.builder().departmentId("DEPT-002").departmentCode("B").departmentDescription("Dept B").locationId("LOC-001").build()
            );

            when(departmentsService.listDepartments(1, 20)).thenReturn(dtos);

            mockMvc.perform(get("/api/v1/location/LOC-001/department")
                            .param("page", "1")
                            .param("limit", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.length()").value(2))
                    .andExpect(jsonPath("$.page").value(1))
                    .andExpect(jsonPath("$.limit").value(20));
        }

        @Test
        @DisplayName("should return 200 with empty list when no departments exist")
        void shouldReturn200WithEmptyList() throws Exception {
            when(departmentsService.listDepartments(1, 20)).thenReturn(List.of());

            mockMvc.perform(get("/api/v1/location/LOC-001/department")
                            .param("page", "1")
                            .param("limit", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.length()").value(0));
        }
    }
}
