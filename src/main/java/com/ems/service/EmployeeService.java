package com.ems.service;

import com.ems.dto.DashboardStatsDTO;
import com.ems.dto.EmployeeDTO;
import com.ems.dto.PagedResponse;

import java.util.List;

public interface EmployeeService {
    EmployeeDTO createEmployee(EmployeeDTO employeeDTO);
    EmployeeDTO getEmployeeById(Long id);
    PagedResponse<EmployeeDTO> getAllEmployees(int page, int size, String sortBy, String sortDir, String search, Long departmentId);
    List<EmployeeDTO> getAllEmployeesList();
    List<EmployeeDTO> getEmployeesByDepartmentId(Long departmentId);
    EmployeeDTO updateEmployee(Long id, EmployeeDTO employeeDTO);
    void deleteEmployee(Long id);
    EmployeeDTO updateEmployeePhoto(Long id, String photoPath);
    DashboardStatsDTO getDashboardStats();
}
