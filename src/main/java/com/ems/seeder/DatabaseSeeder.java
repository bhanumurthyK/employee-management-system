package com.ems.seeder;

import com.ems.entity.Department;
import com.ems.entity.Employee;
import com.ems.repository.DepartmentRepository;
import com.ems.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Seeds the database with initial sample data on first run.
 * Checks if data already exists to avoid duplication.
 */
@Component
public class DatabaseSeeder implements CommandLineRunner {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    @Autowired
    public DatabaseSeeder(DepartmentRepository departmentRepository, EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Only seed if tables are empty
        if (departmentRepository.count() == 0) {
            System.out.println("Seeding initial department and employee data...");

            // Create Departments
            Department hr = departmentRepository.save(new Department("Human Resources", "Floor 1 - Building A"));
            Department it = departmentRepository.save(new Department("Information Technology", "Floor 3 - Building B"));
            Department finance = departmentRepository.save(new Department("Finance & Accounting", "Floor 2 - Building A"));
            Department operations = departmentRepository.save(new Department("Operations", "Floor 1 - Building C"));

            // Create Employees
            employeeRepository.save(new Employee("Alice", "Johnson", "alice.johnson@ems.com", "9876543210",
                    new BigDecimal("75000.00"), LocalDate.of(2022, 3, 15), null, hr));

            employeeRepository.save(new Employee("Bob", "Smith", "bob.smith@ems.com", "9876543211",
                    new BigDecimal("95000.00"), LocalDate.of(2021, 7, 1), null, it));

            employeeRepository.save(new Employee("Carol", "Williams", "carol.w@ems.com", "9876543212",
                    new BigDecimal("85000.00"), LocalDate.of(2023, 1, 10), null, it));

            employeeRepository.save(new Employee("David", "Brown", "david.brown@ems.com", "9876543213",
                    new BigDecimal("70000.00"), LocalDate.of(2022, 9, 20), null, finance));

            employeeRepository.save(new Employee("Eva", "Davis", "eva.davis@ems.com", "9876543214",
                    new BigDecimal("65000.00"), LocalDate.of(2023, 6, 5), null, operations));

            System.out.println("Seeding complete! 4 departments and 5 employees created.");
        } else {
            System.out.println("Database already has data. Skipping seeder.");
        }
    }
}
