package com.egorov.springdatatasks.controller;

import com.egorov.springdatatasks.dto.CreateDepartmentDto;
import com.egorov.springdatatasks.entity.Department;
import com.egorov.springdatatasks.service.DepartmentService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DepartmentController.class)
public class DepartmentControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private DepartmentService departmentService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createDepartment_ShouldReturnCreated() throws Exception {
        CreateDepartmentDto dto = new CreateDepartmentDto();
        dto.setName("IT Department");

        Department department = new Department("IT Department");
        department.setId(1L);

        when(departmentService.createDepartment("IT Department")).thenReturn(department);

        mockMvc.perform(post("/api/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("IT Department"));
    }

    @Test
    void createDepartment_WithEmptyName_ShouldReturnBadRequest() throws Exception {
        CreateDepartmentDto dto = new CreateDepartmentDto();
        dto.setName("");

        mockMvc.perform(post("/api/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllDepartments_ShouldReturnList() throws Exception {
        List<Department> departments = Arrays.asList(
                new Department("IT"),
                new Department("HR")
        );

        when(departmentService.getAllDepartments()).thenReturn(departments);

        mockMvc.perform(get("/api/departments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("IT"))
                .andExpect(jsonPath("$[1].name").value("HR"));
    }

    @Test
    void getDepartmentById_WhenExists_ShouldReturnDepartment() throws Exception {
        Department department = new Department("IT");
        department.setId(1L);

        when(departmentService.getDepartmentById(1L)).thenReturn(department);

        mockMvc.perform(get("/api/departments/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("IT"));
    }

    @Test
    void getDepartmentById_WhenNotExists_ShouldReturnNotFound() throws Exception {
        when(departmentService.getDepartmentById(99L)).thenReturn(null);

        mockMvc.perform(get("/api/departments/99"))
                .andExpect(status().isNotFound());
    }
}