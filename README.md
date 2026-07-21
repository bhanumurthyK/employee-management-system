# 📋 Employee Management System (EMS)

> A full-stack Java web application built with Spring Boot REST APIs and a Vanilla HTML/CSS/JS frontend.
> Designed to demonstrate real-world Java backend development skills for fresher-level interviews.

---

## 📁 Project Structure

```
employee-management-system/
│
├── pom.xml                                          # Maven build config & all dependencies
│
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── ems/
        │           │
        │           ├── EmployeeManagementSystemApplication.java   ← Spring Boot Entry Point
        │           │
        │           ├── config/
        │           │   ├── SecurityConfig.java      ← Spring Security (Session-based Auth)
        │           │   └── WebConfig.java           ← Static resource handler for /uploads/**
        │           │
        │           ├── controller/
        │           │   ├── DepartmentController.java  ← REST API: GET, POST, PUT, DELETE /api/departments
        │           │   └── EmployeeController.java    ← REST API: CRUD + Photo Upload + Dashboard Stats
        │           │
        │           ├── dto/
        │           │   ├── DepartmentDTO.java         ← Data Transfer Object for Department
        │           │   ├── EmployeeDTO.java            ← Data Transfer Object for Employee
        │           │   ├── PagedResponse.java          ← Generic paginated response wrapper
        │           │   └── DashboardStatsDTO.java      ← Dashboard statistics response
        │           │
        │           ├── entity/
        │           │   ├── Department.java            ← JPA Entity → 'department' table
        │           │   └── Employee.java              ← JPA Entity → 'employee' table (ManyToOne → Department)
        │           │
        │           ├── exception/
        │           │   ├── ResourceNotFoundException.java   ← Custom 404 exception
        │           │   └── GlobalExceptionHandler.java      ← @ControllerAdvice — catches all exceptions
        │           │
        │           ├── repository/
        │           │   ├── DepartmentRepository.java  ← JpaRepository + search query
        │           │   └── EmployeeRepository.java    ← JpaRepository + search, pagination, dept-count queries
        │           │
        │           ├── seeder/
        │           │   └── DatabaseSeeder.java        ← Populates DB with initial data on first run
        │           │
        │           └── service/
        │               ├── DepartmentService.java         ← Service Interface
        │               ├── EmployeeService.java            ← Service Interface
        │               ├── FileStorageService.java         ← File upload logic (save/delete photos)
        │               └── impl/
        │                   ├── DepartmentServiceImpl.java  ← Business logic implementation
        │                   └── EmployeeServiceImpl.java    ← Business logic implementation
        │
        └── resources/
            ├── application.properties               ← DB config, Hibernate, File Upload, Swagger
            └── static/                              ← Vanilla Frontend (served by embedded Tomcat)
                ├── login.html                       ← Admin Login page
                ├── index.html                       ← Dashboard (stats + recent employees)
                ├── departments.html                 ← Department list with search, sort, pagination, CRUD
                ├── employees.html                   ← Employee list with search, filter, sort, pagination, CRUD
                ├── css/
                │   └── style.css                   ← Complete design system (CSS Variables, Flexbox, Grid)
                └── js/
                    └── api.js                      ← Centralized Fetch API + logout helper
```

---

## 🗄️ Database Design

```
┌─────────────────────┐          ┌──────────────────────────┐
│     department      │          │         employee          │
├─────────────────────┤          ├──────────────────────────┤
│ id         BIGINT PK│◄─────────│ department_id   BIGINT FK│
│ department_name     │   Many   │ id              BIGINT PK │
│ location            │──────────│ first_name               │
│ created_at          │          │ last_name                │
└─────────────────────┘          │ email           UNIQUE   │
                                 │ phone                    │
                                 │ salary          DECIMAL  │
                                 │ joining_date    DATE     │
                                 │ photo           VARCHAR  │
                                 │ created_at               │
                                 └──────────────────────────┘
Relationship: Department (1) ──── Employee (Many)
```

---

## 🌐 REST API Endpoints

### Department APIs  (`/api/departments`)
| Method | Endpoint                       | Description                              |
|--------|-------------------------------|------------------------------------------|
| GET    | `/api/departments`            | Get all departments (paginated, sortable, searchable) |
| GET    | `/api/departments/all`        | Get all departments (simple list for dropdowns) |
| GET    | `/api/departments/{id}`       | Get department by ID                     |
| POST   | `/api/departments`            | Create new department                    |
| PUT    | `/api/departments/{id}`       | Update department                        |
| DELETE | `/api/departments/{id}`       | Delete department                        |

### Employee APIs  (`/api/employees`)
| Method | Endpoint                           | Description                              |
|--------|------------------------------------|------------------------------------------|
| GET    | `/api/employees`                   | Get all employees (paginated, sortable, searchable, filterable by dept) |
| GET    | `/api/employees/all`               | Get all employees (simple list)          |
| GET    | `/api/employees/{id}`              | Get employee by ID                       |
| GET    | `/api/employees/department/{id}`   | Get employees by department              |
| GET    | `/api/employees/dashboard/stats`   | Get dashboard stats (counts, dept breakdown) |
| POST   | `/api/employees`                   | Create new employee                      |
| PUT    | `/api/employees/{id}`              | Update employee                          |
| DELETE | `/api/employees/{id}`              | Delete employee                          |
| POST   | `/api/employees/{id}/photo`        | Upload/update employee photo (multipart) |

### Other Routes
| URL                        | Description                  |
|---------------------------|------------------------------|
| `/login.html`              | Admin Login page             |
| `/perform_login`           | Spring Security login handler|
| `/perform_logout`          | Spring Security logout handler|
| `/swagger-ui.html`         | Swagger API documentation    |
| `/uploads/{filename}`      | Serve uploaded employee photos|

---

## 🛠️ Tech Stack

| Layer        | Technology                            |
|--------------|---------------------------------------|
| Language     | Java 17                               |
| Framework    | Spring Boot 4.1.0                     |
| Security     | Spring Security (Session-based)       |
| ORM          | Hibernate / Spring Data JPA           |
| Database     | MySQL                                 |
| Build Tool   | Maven                                 |
| API Docs     | SpringDoc OpenAPI / Swagger UI        |
| Frontend     | HTML5, CSS3, Vanilla JavaScript (ES6) |
| HTTP Client  | Fetch API                             |
| IDE          | IntelliJ IDEA                         |
| Testing Tool | Postman                               |

---

## 🧠 Skills & Concepts Used

### 1. Spring Boot
- `@SpringBootApplication` — auto-configuration entry point
- Embedded Tomcat server — no external deployment needed
- `application.properties` — centralized configuration
- Spring Boot Starters (`web`, `data-jpa`, `security`, `validation`)
- `CommandLineRunner` — for database seeding on startup

### 2. Spring Core (IoC & Dependency Injection)
- `@Component`, `@Service`, `@Repository`, `@RestController` — stereotype annotations
- **Constructor Injection** — best practice for testability
- `@Autowired` — wiring beans from the IoC container

### 3. Spring Data JPA
- `JpaRepository<Entity, ID>` — CRUD + pagination out of the box
- **Derived Query Methods** — e.g., `findByDepartmentId()`, `findByDepartmentNameContainingIgnoreCase()`
- **Custom JPQL Queries** — `@Query` for search across multiple fields
- `Pageable` + `PageRequest.of(page, size, sort)` — pagination and sorting
- `Page<T>` — paginated response with metadata

### 4. Hibernate ORM
- `@Entity`, `@Table` — mapping Java classes to DB tables
- `@Id`, `@GeneratedValue(strategy = IDENTITY)` — primary key auto-increment
- `@Column` — column mapping with constraints
- `@ManyToOne` + `@JoinColumn` — relational mapping (Employee → Department)
- `@PrePersist` — lifecycle hook to auto-set `createdAt`
- `FetchType.LAZY` — efficient loading of related entities

### 5. Spring Security (Session-based Authentication)
- `SecurityFilterChain` bean — defines security rules
- `HttpSecurity` — configures URL protection, login, and logout
- `InMemoryUserDetailsManager` — in-memory admin user
- `BCryptPasswordEncoder` — secure password hashing
- Form Login — `loginProcessingUrl`, `defaultSuccessUrl`, `failureUrl`
- Logout — `deleteCookies("JSESSIONID")`, `logoutSuccessUrl`
- `@CrossOrigin` — CORS configuration for REST controllers

### 6. REST API Design
- `@RestController` — combines `@Controller` + `@ResponseBody`
- `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`
- `@PathVariable` — extract values from URL path
- `@RequestParam` — optional/required query parameters (page, size, search, sort)
- `@RequestBody` — deserialize JSON request body
- `ResponseEntity<T>` — full HTTP response control (status codes + body)
- `MediaType.MULTIPART_FORM_DATA_VALUE` — file upload endpoint
- HTTP Status Codes — `200 OK`, `201 CREATED`, `204 NO CONTENT`, `400`, `404`, `500`

### 7. Validation
- `@Valid` — triggers validation on incoming request bodies
- `@NotBlank` — string must not be null or blank
- `@NotNull` — field must not be null
- `@Email` — validates email format
- `@Size(min, max)` — string length constraints
- Frontend validation — HTML5 `required`, `type="email"`, `minlength`

### 8. Exception Handling
- Custom exception: `ResourceNotFoundException` with `@ResponseStatus(NOT_FOUND)`
- `@ControllerAdvice` + `@ExceptionHandler` — global exception handler
- Handles: `ResourceNotFoundException`, `MethodArgumentNotValidException`, `Exception`
- Structured JSON error responses with `timestamp`, `message`, `status`

### 9. DTO Pattern (Data Transfer Object)
- `EmployeeDTO`, `DepartmentDTO` — decouple API layer from entity layer
- Prevents accidental exposure of internal entity fields
- `PagedResponse<T>` — generic wrapper for paginated API results
- `DashboardStatsDTO` — aggregated stats response object
- Entity ↔ DTO conversion via `mapToDTO()` methods in service layer

### 10. File Upload
- `MultipartFile` — Spring's abstraction for uploaded files
- `FileStorageService` — stores files in `uploads/` directory with UUID names
- `WebMvcConfigurer.addResourceHandlers()` — serves uploaded files at `/uploads/**`
- `spring.servlet.multipart.*` properties — configure size limits

### 11. Frontend — Vanilla HTML/CSS/JS
- **Fetch API** (`async/await`) — modern HTTP requests to REST backend
- **FormData** — for multipart photo upload
- **DOM Manipulation** — dynamic table rendering, modal toggling
- **CSS Variables** (`:root`) — consistent design tokens
- **CSS Flexbox & Grid** — responsive layouts
- **CSS Animations** — `@keyframes` for modal slide-in and alert fade-in
- **Debouncing** — prevents excessive API calls during search typing
- **Pagination** — client-side pagination controls rendered from API metadata
- Session redirect handling — detects 302 redirects to login

### 12. Layered Architecture
```
Controller (REST API) → Service (Business Logic) → Repository (Data Access) → Database
         ↕DTO                    ↕Entity                    ↕Entity
```

### 13. Swagger / OpenAPI
- `springdoc-openapi-starter-webmvc-ui` dependency
- `@Tag`, `@Operation` annotations on controllers
- Auto-generated API docs at `http://localhost:8080/swagger-ui.html`

---

## 🚀 How to Run

1. **MySQL**: Ensure MySQL is running. Create DB manually or let Hibernate create it:
   ```sql
   CREATE DATABASE IF NOT EXISTS ems_db;
   ```

2. **Configure credentials** in `application.properties`:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=your_password
   ```

3. **Run** from IntelliJ or terminal:
   ```bash
   ./mvnw spring-boot:run
   ```

4. **Open browser**:
   - Login: `http://localhost:8080/login.html`
   - Credentials: `admin` / `admin123`
   - Swagger: `http://localhost:8080/swagger-ui.html`

---

## 👤 Default Credentials
| Role  | Username | Password  |
|-------|----------|-----------|
| Admin | `admin`  | `admin123`|

---

## 📌 Key Interview Topics Covered

✔️ Spring Boot Auto-Configuration  
✔️ Constructor-based Dependency Injection  
✔️ JPA Entity Relationships (ManyToOne)  
✔️ Spring Data JPA — Pagination & Sorting  
✔️ Custom JPQL Queries  
✔️ REST API Design (CRUD)  
✔️ Session-based Authentication (Spring Security)  
✔️ DTO Pattern & Entity Mapping  
✔️ Global Exception Handling  
✔️ Bean Validation  
✔️ File Upload with MultipartFile  
✔️ Layered Architecture (Controller → Service → Repository)  
✔️ Frontend-Backend Integration (Fetch API)  
✔️ Swagger/OpenAPI Documentation  
