package com.ems.dto;

/**
 * Response DTO for dashboard statistics.
 */
public class DashboardStatsDTO {

    private long totalEmployees;
    private long totalDepartments;
    private java.util.Map<String, Long> employeesPerDepartment;

    public DashboardStatsDTO() {}

    public long getTotalEmployees() { return totalEmployees; }
    public void setTotalEmployees(long totalEmployees) { this.totalEmployees = totalEmployees; }

    public long getTotalDepartments() { return totalDepartments; }
    public void setTotalDepartments(long totalDepartments) { this.totalDepartments = totalDepartments; }

    public java.util.Map<String, Long> getEmployeesPerDepartment() { return employeesPerDepartment; }
    public void setEmployeesPerDepartment(java.util.Map<String, Long> employeesPerDepartment) {
        this.employeesPerDepartment = employeesPerDepartment;
    }
}
