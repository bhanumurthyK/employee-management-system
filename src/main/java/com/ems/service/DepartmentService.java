package com.ems.service;

import com.ems.dto.DepartmentDTO;
import com.ems.dto.PagedResponse;

import java.util.List;

public interface DepartmentService {
    DepartmentDTO createDepartment(DepartmentDTO departmentDTO);
    DepartmentDTO getDepartmentById(Long id);
    List<DepartmentDTO> getAllDepartments();
    PagedResponse<DepartmentDTO> getAllDepartmentsPaged(int page, int size, String sortBy, String sortDir, String search);
    DepartmentDTO updateDepartment(Long id, DepartmentDTO departmentDTO);
    void deleteDepartment(Long id);
}
