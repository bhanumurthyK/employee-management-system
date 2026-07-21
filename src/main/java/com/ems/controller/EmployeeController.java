package com.ems.controller;

import com.ems.dto.DashboardStatsDTO;
import com.ems.dto.EmployeeDTO;
import com.ems.dto.PagedResponse;
import com.ems.service.EmployeeService;
import com.ems.service.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins = "*")
@Tag(name = "Employee API", description = "CRUD and file upload operations for Employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final FileStorageService fileStorageService;

    @Autowired
    public EmployeeController(EmployeeService employeeService, FileStorageService fileStorageService) {
        this.employeeService = employeeService;
        this.fileStorageService = fileStorageService;
    }

    @PostMapping
    @Operation(summary = "Create a new employee")
    public ResponseEntity<EmployeeDTO> createEmployee(@Valid @RequestBody EmployeeDTO employeeDTO) {
        return new ResponseEntity<>(employeeService.createEmployee(employeeDTO), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get employee by ID")
    public ResponseEntity<EmployeeDTO> getEmployeeById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }

    /**
     * Paginated, sortable, searchable list of employees.
     * Optional filter by departmentId.
     * GET /api/employees?page=0&size=10&sortBy=firstName&sortDir=asc&search=alice&departmentId=1
     */
    @GetMapping
    @Operation(summary = "Get all employees with pagination, sorting, and search")
    public ResponseEntity<PagedResponse<EmployeeDTO>> getAllEmployees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "firstName") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long departmentId) {
        return ResponseEntity.ok(employeeService.getAllEmployees(page, size, sortBy, sortDir, search, departmentId));
    }

    @GetMapping("/all")
    @Operation(summary = "Get all employees (simple list, no pagination)")
    public ResponseEntity<List<EmployeeDTO>> getAllEmployeesList() {
        return ResponseEntity.ok(employeeService.getAllEmployeesList());
    }

    @GetMapping("/department/{departmentId}")
    @Operation(summary = "Get employees by department ID")
    public ResponseEntity<List<EmployeeDTO>> getEmployeesByDepartment(@PathVariable Long departmentId) {
        return ResponseEntity.ok(employeeService.getEmployeesByDepartmentId(departmentId));
    }

    @GetMapping("/dashboard/stats")
    @Operation(summary = "Get dashboard statistics (total counts, employees per department)")
    public ResponseEntity<DashboardStatsDTO> getDashboardStats() {
        return ResponseEntity.ok(employeeService.getDashboardStats());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update employee by ID")
    public ResponseEntity<EmployeeDTO> updateEmployee(@PathVariable Long id,
                                                      @Valid @RequestBody EmployeeDTO employeeDTO) {
        return ResponseEntity.ok(employeeService.updateEmployee(id, employeeDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete employee by ID")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Upload/update photo for an employee.
     * POST /api/employees/{id}/photo  (multipart/form-data, field: photo)
     */
    @PostMapping(value = "/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload or update an employee's profile photo")
    public ResponseEntity<EmployeeDTO> uploadPhoto(@PathVariable Long id,
                                                   @RequestParam("photo") MultipartFile file) {
        String photoPath = fileStorageService.storeFile(file);
        return ResponseEntity.ok(employeeService.updateEmployeePhoto(id, photoPath));
    }
}
