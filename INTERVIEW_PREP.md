# 🎓 Employee Management System (EMS) — Interview Prep & Project Guide

This guide is designed to prepare you for technical interviews. It contains detailed explanations of how the application is built, diagrams of the project, all skills used, and a compilation of interview questions categorized by topic.

---

## 📁 1. Project Structure

Below is the color-coded project structure representing a classic multi-layered Java web application structure.

![Project Structure Diagram](C:\Users\kotta\.gemini\antigravity-ide\brain\06cd2acd-fc0b-45e9-ac4b-d1434a83e505\ems_project_structure_1782906856729.png)

---

## 🗄️ 2. Database Design (ERD)

The application models a relationship between two tables: `department` and `employee`. It is a **One-to-Many** relationship: one department can contain multiple employees, but each employee belongs to exactly one department.

![Database Design ERD](C:\Users\kotta\.gemini\antigravity-ide\brain\06cd2acd-fc0b-45e9-ac4b-d1434a83e505\ems_database_design_1782906823239.png)

---

## 🏗️ 3. Application Architecture & Data Flow

This diagram illustrates how requests travel through the application layer by layer:

![Application Architecture](C:\Users\kotta\.gemini\antigravity-ide\brain\06cd2acd-fc0b-45e9-ac4b-d1434a83e505\ems_architecture_flow_1782906883449.png)

---

## 🛠️ 4. Technical Skills & Concepts Implemented

Here is a complete list of every skill and concept implemented in this project:

| Category | Skills & Concepts Used |
|---|---|
| **Spring Boot Core** | Starters, Auto-Configuration, Dependency Injection (Constructor-based), Properties-based Config, `CommandLineRunner` |
| **Data Access & ORM** | Spring Data JPA, Hibernate, JpaRepository, JPQL Custom Queries (`@Query`), Relationship Mapping (`@ManyToOne`, `@JoinColumn`), Fetch Types (`LAZY`), Primary Key Generation Strategies |
| **REST APIs** | `@RestController`, `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`, `ResponseEntity`, `@PathVariable`, `@RequestParam`, `@RequestBody`, HTTP status code mappings |
| **Validation** | Jakarta Bean Validation API (`@Valid`, `@NotBlank`, `@Email`, `@NotNull`, `@Size`) |
| **Exception Handling** | Global controller advice (`@ControllerAdvice`), custom unchecked exceptions (`ResourceNotFoundException`), custom JSON error modeling |
| **Spring Security** | `SecurityFilterChain` bean configurations, form-based login/logout handling, session management, URL whitelisting, password encryption (`BCryptPasswordEncoder`) |
| **Advanced Features** | Pagination (`Pageable`), sorting (`Sort`), multi-field text search (`LIKE`), multipart photo uploading (`MultipartFile`), local file storage routing (`WebMvcConfigurer`) |
| **Frontend** | HTML5 (forms, layouts), CSS3 (CSS Variables, Flexbox, Grid, keyframe animations), Vanilla JS (async/await, ES6, Fetch API, FormData, debouncing) |
| **Documentation & Tooling** | SpringDoc OpenAPI / Swagger UI integration, Maven build automation |

---

## 🧠 5. How Key Features Work (Basic to Advanced)

### Q1. How does the database automatically initialize without manual creation?
**A:** We appended `createDatabaseIfNotExist=true` to the JDBC connection URL in `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ems_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
```
When Hibernate connects during the startup phase, the MySQL JDBC driver checks if the database schema `ems_db` exists. If not, it runs a SQL `CREATE DATABASE` command behind the scenes. Following that, Hibernate's `spring.jpa.hibernate.ddl-auto=update` property reads the `@Entity` classes and executes `CREATE TABLE` statements for the `department` and `employee` tables.

### Q2. What is the lifecycle of an Employee Photo Upload?
1. **Selection:** The administrator selects an image file through the HTML form.
2. **First Request (Save Data):** The form triggers a standard JSON API call using `fetch()` to `POST /api/employees` to save textual employee details. This returns the generated employee entity with its database `ID`.
3. **FormData Compilation:** In JavaScript, we check if an image file was selected. If yes, we instantiate a `FormData` object:
   ```javascript
   const formData = new FormData();
   formData.append('photo', photoFile);
   ```
4. **Second Request (Save File):** We send a `POST` request to `/api/employees/{id}/photo` containing the `formData` object.
5. **Backend Processing:**
   - The controller interceptor receives the payload via `MultipartFile`.
   - `FileStorageService` generates a unique UUID name to avoid collisions (e.g. `4b83-a9d0.png`), saves it locally to the `uploads/` root folder, and returns the path string `/uploads/4b83-a9d0.png`.
   - The employee's `photo` field in the database is updated with this path.
6. **Web Resource Mapping:** To let browsers display this photo, `WebConfig.java` implements `WebMvcConfigurer` to map any URL request starting with `/uploads/**` directly to the absolute local directory where the files reside on the disk.

### Q3. How does Session-based Authentication work in our Spring Security configuration?
- When the application starts, Spring Security registers a filter chain.
- All requests are intercepted. If the request doesn't have an active session cookie (`JSESSIONID`) and is trying to access protected URLs (like `/index.html` or `/api/**`), the security chain blocks the request and redirects the user to `/login.html`.
- When the admin submits the login form to `/perform_login`, Spring Security matches the inputs against the registered user in `SecurityConfig` (`admin` / `admin123`) using `BCryptPasswordEncoder`.
- If successful, a session is initialized on the server, a cookie named `JSESSIONID` is sent to the browser, and the user is redirected to the home dashboard.
- Clicking "Logout" sends a request to `/perform_logout` which invalidates the session and deletes the client-side cookie.

---

## 📝 6. Topic-wise Interview Questions & Answers

### 🟢 Topic 1: Spring Boot & Spring Core

#### Q1. What is the purpose of `@SpringBootApplication`?
**Answer:** It is a convenience annotation that combines three key annotations:
1. `@SpringBootConfiguration`: Registers the class as a configuration source.
2. `@EnableAutoConfiguration`: Tells Spring Boot to start adding beans based on classpath settings, dependencies, and properties.
3. `@ComponentScan`: Tells Spring to scan the package (and its sub-packages) for components, services, controllers, and configurations.

#### Q2. Why did we use Constructor Injection instead of `@Autowired` field injection?
**Answer:** Constructor injection is the recommended best practice because:
- It makes the dependencies **immutable** (fields can be declared `final`).
- It prevents **NullPointerException** runtime errors since the class cannot be instantiated without its dependencies.
- It makes **unit testing** easier because dependencies can be easily mocked and passed in via constructors without using reflection utilities.

#### Q3. What is the difference between `@Component`, `@Service`, and `@Repository`?
**Answer:**
- `@Component` is a generic stereotype annotation for any Spring-managed component.
- `@Service` is a specialization of `@Component` used for business service layers. It has no special behavior but serves a semantic purpose.
- `@Repository` is a specialization of `@Component` used for data access layers. It automatically translates database-specific persistence exceptions into Spring's unified `DataAccessException` hierarchy.

---

### 🔵 Topic 2: Spring Data JPA & Hibernate

#### Q1. What is the difference between Lazy Loading and Eager Loading in JPA?
**Answer:**
- **Lazy Loading (`FetchType.LAZY`)**: The associated entity (e.g., Department inside Employee) is not loaded from the database until it is explicitly accessed (e.g., calling `employee.getDepartment()`). It uses proxy objects.
- **Eager Loading (`FetchType.EAGER`)**: The associated entity is loaded immediately along with the parent entity using a database `JOIN` query.
- *Best Practice:* Use Lazy loading by default to prevent memory overhead and database performance bottlenecks. We used `FetchType.LAZY` on `@ManyToOne` in the `Employee` entity.

#### Q2. How does Spring Data JPA generate SQL queries without code?
**Answer:** Through query derivation. Spring Data JPA parses the method names in interfaces extending `JpaRepository` (e.g. `findByDepartmentId`) using prefixes like `find...By`, `read...By`, or `count...By`, and parses the remaining tokens to build JPQL queries automatically using reflection at application startup.

#### Q3. What is Hibernate's dirty checking mechanism?
**Answer:** When an entity is loaded into the Hibernate persistence context, Hibernate keeps a copy of the entity snapshot. When a transaction is committed, Hibernate compares the current state of the entity with the snapshot. If any modifications are detected, it automatically executes SQL `UPDATE` queries without requiring a manual call to `.save()`.

---

### 🟣 Topic 3: REST APIs & Controller Design

#### Q1. What is the difference between `@RestController` and `@Controller`?
**Answer:** `@RestController` is a specialized annotation that combines `@Controller` and `@ResponseBody`. It ensures that all controller methods return data (usually serialized JSON/XML) directly in the HTTP response body instead of resolving to a view template (like Thymeleaf or JSP).

#### Q2. When should you use `@RequestParam` vs `@PathVariable`?
**Answer:**
- `@PathVariable` is used to extract placeholders defined directly in the URL path URI, typically representing resource identifiers (e.g. `/api/employees/{id}`).
- `@RequestParam` is used to extract query parameters appended after the `?` character in the URL (e.g. `/api/employees?page=0&size=10`), typically used for optional filters, sorting, search keys, and pagination.

#### Q3. What is CORS and how did we handle it?
**Answer:** Cross-Origin Resource Sharing (CORS) is a browser security mechanism that restricts web applications from making requests to a different domain than the one that served the initial page. We handled it in Spring Boot by adding the `@CrossOrigin(origins = "*")` annotation to our controllers, allowing our vanilla HTML frontend pages to make API requests to port `8080` safely.

---

### 🟡 Topic 4: Validations & Exception Handling

#### Q1. How does global exception handling work in Spring Boot?
**Answer:** We use the `@ControllerAdvice` annotation to register a class as a global interceptor for exceptions thrown by any controller. Inside this class, methods annotated with `@ExceptionHandler` intercept specific exceptions (like `ResourceNotFoundException`), construct a structured error payload, and return it with appropriate HTTP status codes (e.g., `404 Not Found`).

#### Q2. How do `@Valid` and binding validations operate?
**Answer:** When a controller method parameter is annotated with `@Valid`, Spring Boot triggers the validation engine before executing the method. It reads validation rules (like `@NotBlank`, `@Email`) on the target DTO. If any validation fails, it throws a `MethodArgumentNotValidException`, which is caught by our global exception handler to construct a map of validation errors.

---

### 🛜 Topic 5: Frontend Integration & Pagination

#### Q1. How is client-side debouncing implemented during employee searches?
**Answer:** Debouncing delays API execution until the user has stopped typing for a brief period (e.g., 400ms). This prevents spamming the server with database queries on every single keystroke. It is implemented in JS using `setTimeout`:
```javascript
function debounceSearch() {
    clearTimeout(searchTimer);
    searchTimer = setTimeout(() => {
        search = document.getElementById('searchInput').value;
        currentPage = 0;
        loadEmployees();
    }, 400);
}
```

#### Q2. How is pagination handled between Frontend and Backend?
**Answer:**
- **Backend:** The controller receives parameters `page` (current page number) and `size` (records per page) and passes a `Pageable` object to the JPA repository. The repository returns a `Page<Employee>` containing the records plus metadata (`totalElements`, `totalPages`, `last`).
- **Frontend:** The script receives this JSON metadata, renders the corresponding page buttons dynamically, and disables the "Prev" and "Next" buttons appropriately.
