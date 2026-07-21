package com.ems.repository;

import com.ems.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // Find all employees in a department
    List<Employee> findByDepartmentId(Long departmentId);

    // Search employees by name or email with pagination
    @Query("SELECT e FROM Employee e WHERE " +
           "LOWER(e.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(e.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(e.email) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Employee> searchEmployees(@Param("search") String search, Pageable pageable);

    // Get all with pagination
    Page<Employee> findAll(Pageable pageable);

    // Filter by department with pagination and optional search
    @Query("SELECT e FROM Employee e WHERE e.department.id = :deptId AND (" +
           "LOWER(e.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(e.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(e.email) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Employee> findByDepartmentIdAndSearch(@Param("deptId") Long deptId, @Param("search") String search, Pageable pageable);

    // Count employees per department (for dashboard stats)
    @Query("SELECT e.department.id, COUNT(e) FROM Employee e GROUP BY e.department.id")
    List<Object[]> countEmployeesPerDepartment();
}
