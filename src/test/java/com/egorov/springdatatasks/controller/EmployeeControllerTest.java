package com.egorov.springdatatasks.controller;

import com.egorov.springdatatasks.entity.Department;
import com.egorov.springdatatasks.entity.Employee;
import com.egorov.springdatatasks.projection.EmployeeProjection;
import com.egorov.springdatatasks.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
public class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    @Autowired
    private ObjectMapper objectMapper;

    private Employee employee;
    private Department department;
    private EmployeeProjection projection;

    @BeforeEach
    void setUp() {
        department = new Department();
        department.setId(1L);
        department.setName("IT Department");

        employee = new Employee();
        employee.setId(1L);
        employee.setFirstName("Иван");
        employee.setLastName("Иванов");
        employee.setPosition("Developer");
        employee.setSalary(120000.0);
        employee.setDepartment(department);

        projection = new EmployeeProjection() {
            public String getPosition() { return "Developer"; }
            public String getDepartmentName() { return "IT Department"; }
            public String getFullName() { return "Иван Иванов"; }
        };
    }


    @Test
    void getAllEmployees_ShouldReturnListOfProjections() throws Exception {
        List<EmployeeProjection> projections = Arrays.asList(projection);
        when(employeeService.getAllEmployeeProjections()).thenReturn(projections);

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].position").value("Developer"))
                .andExpect(jsonPath("$[0].departmentName").value("IT Department"))
                .andExpect(jsonPath("$[0].fullName").value("Иван Иванов"));
    }

    @Test
    void getEmployeeById_WhenExists_ShouldReturnProjection() throws Exception {
        when(employeeService.getEmployeeProjectionById(1L)).thenReturn(projection);

        mockMvc.perform(get("/api/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.position").value("Developer"))
                .andExpect(jsonPath("$.departmentName").value("IT Department"))
                .andExpect(jsonPath("$.fullName").value("Иван Иванов"));
    }

    @Test
    void getEmployeeById_WhenNotExists_ShouldReturnNotFound() throws Exception {
        when(employeeService.getEmployeeProjectionById(99L)).thenThrow(new RuntimeException("Not found"));

        mockMvc.perform(get("/api/employees/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createEmployee_ShouldReturnCreatedEmployee() throws Exception {
        when(employeeService.createEmployee(any(Employee.class))).thenReturn(employee);

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employee)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.position").value("Developer"))
                .andExpect(jsonPath("$.salary").value(120000.0));
    }

    @Test
    void getEmployeeEntityById_WhenExists_ShouldReturnEmployee() throws Exception {
        when(employeeService.getEmployeeById(1L)).thenReturn(employee);

        mockMvc.perform(get("/api/employees/entity/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.position").value("Developer"))
                .andExpect(jsonPath("$.salary").value(120000.0));
    }


    @Test
    void getEmployeeEntityById_WhenNotExists_ShouldReturnNotFound() throws Exception {
        when(employeeService.getEmployeeById(99L)).thenThrow(new RuntimeException("Not found"));

        mockMvc.perform(get("/api/employees/entity/99"))
                .andExpect(status().isNotFound());
    }


    @Test
    void updateEmployee_WhenExists_ShouldReturnUpdatedEmployee() throws Exception {
        Employee updatedEmployee = new Employee();
        updatedEmployee.setId(1L);
        updatedEmployee.setFirstName("Иван");
        updatedEmployee.setLastName("Петров");
        updatedEmployee.setPosition("Senior Developer");
        updatedEmployee.setSalary(150000.0);
        updatedEmployee.setDepartment(department);

        when(employeeService.updateEmployee(eq(1L), any(Employee.class))).thenReturn(updatedEmployee);

        mockMvc.perform(put("/api/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedEmployee)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Иван"))
                .andExpect(jsonPath("$.lastName").value("Петров"))
                .andExpect(jsonPath("$.position").value("Senior Developer"))
                .andExpect(jsonPath("$.salary").value(150000.0));
    }

    @Test
    void deleteEmployee_WhenExists_ShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/employees/1"))
                .andExpect(status().isNoContent());
    }
}