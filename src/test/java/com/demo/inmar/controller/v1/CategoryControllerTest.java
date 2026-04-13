package com.demo.inmar.controller.v1;

import com.demo.inmar.config.ControllerTest;
import com.demo.inmar.exceptions.CategoryNotFoundException;
import com.demo.inmar.exceptions.DepartmentNotFoundException;
import com.demo.inmar.exceptions.LocationNotFoundException;
import com.demo.inmar.models.dto.CategoryDTO;
import com.demo.inmar.security.JwtAuthEntryPoint;
import com.demo.inmar.security.JwtUtil;
import com.demo.inmar.security.UserDetailsServiceImpl;
import com.demo.inmar.service.CategoryService;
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

@ControllerTest(controllers = CategoryController.class)
@WithMockUser
class CategoryControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    CategoryService categoryService;

    @MockitoBean
    JwtUtil jwtUtil;

    @MockitoBean
    UserDetailsServiceImpl userDetailsService;

    @MockitoBean
    JwtAuthEntryPoint jwtAuthEntryPoint;

    @Nested
    @DisplayName("POST /api/v1/location/{locationId}/department/{departmentId}/category")
    class CreateCategory {

        @Test
        @DisplayName("should return 201 with created category")
        void shouldReturn201OnCreate() throws Exception {
            CategoryDTO dto = CategoryDTO.builder()
                    .categoryId("CAT-001")
                    .categoryCode("FOOD")
                    .categoryDescription("Food category")
                    .departmentId("DEPT-001")
                    .build();

            when(categoryService.createCategory(eq("LOC-001"), eq("DEPT-001"), any())).thenReturn(dto);

            mockMvc.perform(post("/api/v1/location/LOC-001/department/DEPT-001/category")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    { "code": "FOOD", "description": "Food category" }
                                    """))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value("CAT-001"))
                    .andExpect(jsonPath("$.code").value("FOOD"));
        }

        @Test
        @DisplayName("should return 404 when location not found")
        void shouldReturn404WhenLocationNotFound() throws Exception {
            when(categoryService.createCategory(eq("INVALID"), eq("DEPT-001"), any()))
                    .thenThrow(new LocationNotFoundException("INVALID"));

            mockMvc.perform(post("/api/v1/location/INVALID/department/DEPT-001/category")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    { "code": "CAT", "description": "desc" }
                                    """))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("should return 404 when department not found")
        void shouldReturn404WhenDepartmentNotFound() throws Exception {
            when(categoryService.createCategory(eq("LOC-001"), eq("INVALID"), any()))
                    .thenThrow(new DepartmentNotFoundException("LOC-001", "INVALID"));

            mockMvc.perform(post("/api/v1/location/LOC-001/department/INVALID/category")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    { "code": "CAT", "description": "desc" }
                                    """))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("should return 400 when body is missing")
        void shouldReturn400WhenBodyMissing() throws Exception {
            mockMvc.perform(post("/api/v1/location/LOC-001/department/DEPT-001/category")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("GET /api/v1/location/{locationId}/department/{departmentId}/category/{categoryId}")
    class GetCategory {

        @Test
        @DisplayName("should return 200 with category when found")
        void shouldReturn200WhenFound() throws Exception {
            CategoryDTO dto = CategoryDTO.builder()
                    .categoryId("CAT-001")
                    .categoryCode("FOOD")
                    .categoryDescription("Food category")
                    .departmentId("DEPT-001")
                    .build();

            when(categoryService.getCategory("LOC-001", "DEPT-001", "CAT-001")).thenReturn(dto);

            mockMvc.perform(get("/api/v1/location/LOC-001/department/DEPT-001/category/CAT-001"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value("CAT-001"))
                    .andExpect(jsonPath("$.code").value("FOOD"));
        }

        @Test
        @DisplayName("should return 404 when category not found")
        void shouldReturn404WhenNotFound() throws Exception {
            when(categoryService.getCategory("LOC-001", "DEPT-001", "INVALID"))
                    .thenThrow(new CategoryNotFoundException("LOC-001", "DEPT-001", "INVALID"));

            mockMvc.perform(get("/api/v1/location/LOC-001/department/DEPT-001/category/INVALID"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("PUT /api/v1/location/{locationId}/department/{departmentId}/category/{categoryId}")
    class UpdateCategory {

        @Test
        @DisplayName("should return 200 with updated category")
        void shouldReturn200OnUpdate() throws Exception {
            CategoryDTO dto = CategoryDTO.builder()
                    .categoryId("CAT-001")
                    .categoryCode("BEVERAGES")
                    .categoryDescription("Beverages category")
                    .departmentId("DEPT-001")
                    .build();

            when(categoryService.updateCategory(eq("LOC-001"), eq("DEPT-001"), eq("CAT-001"), any())).thenReturn(dto);

            mockMvc.perform(put("/api/v1/location/LOC-001/department/DEPT-001/category/CAT-001")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    { "code": "BEVERAGES", "description": "Beverages category" }
                                    """))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value("BEVERAGES"));
        }

        @Test
        @DisplayName("should return 404 when category not found")
        void shouldReturn404WhenNotFound() throws Exception {
            when(categoryService.updateCategory(eq("LOC-001"), eq("DEPT-001"), eq("INVALID"), any()))
                    .thenThrow(new CategoryNotFoundException("LOC-001", "DEPT-001", "INVALID"));

            mockMvc.perform(put("/api/v1/location/LOC-001/department/DEPT-001/category/INVALID")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    { "code": "X", "description": "y" }
                                    """))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("DELETE /api/v1/location/{locationId}/department/{departmentId}/category/{categoryId}")
    class DeleteCategory {

        @Test
        @DisplayName("should return 204 on successful delete")
        void shouldReturn204OnDelete() throws Exception {
            doNothing().when(categoryService).deleteCategory("LOC-001", "DEPT-001", "CAT-001");

            mockMvc.perform(delete("/api/v1/location/LOC-001/department/DEPT-001/category/CAT-001"))
                    .andExpect(status().isNoContent());

            verify(categoryService).deleteCategory("LOC-001", "DEPT-001", "CAT-001");
        }

        @Test
        @DisplayName("should return 404 when category not found")
        void shouldReturn404WhenNotFound() throws Exception {
            doThrow(new CategoryNotFoundException("LOC-001", "DEPT-001", "INVALID"))
                    .when(categoryService).deleteCategory("LOC-001", "DEPT-001", "INVALID");

            mockMvc.perform(delete("/api/v1/location/LOC-001/department/DEPT-001/category/INVALID"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("GET /api/v1/location/{locationId}/department/{departmentId}/category")
    class ListCategories {

        @Test
        @DisplayName("should return 200 with paginated categories")
        void shouldReturn200WithCategories() throws Exception {
            List<CategoryDTO> dtos = List.of(
                    CategoryDTO.builder().categoryId("CAT-001").categoryCode("FOOD").categoryDescription("Food").departmentId("DEPT-001").build(),
                    CategoryDTO.builder().categoryId("CAT-002").categoryCode("BEVERAGE").categoryDescription("Beverage").departmentId("DEPT-001").build()
            );

            when(categoryService.listCategories("LOC-001", "DEPT-001", 1, 20)).thenReturn(dtos);

            mockMvc.perform(get("/api/v1/location/LOC-001/department/DEPT-001/category")
                            .param("page", "1")
                            .param("limit", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.length()").value(2))
                    .andExpect(jsonPath("$.page").value(1))
                    .andExpect(jsonPath("$.limit").value(20));
        }

        @Test
        @DisplayName("should return 200 with empty list when no categories exist")
        void shouldReturn200WithEmptyList() throws Exception {
            when(categoryService.listCategories("LOC-001", "DEPT-001", 1, 20)).thenReturn(List.of());

            mockMvc.perform(get("/api/v1/location/LOC-001/department/DEPT-001/category")
                            .param("page", "1")
                            .param("limit", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.length()").value(0));
        }
    }
}
