package com.example;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Spring Boot Application with OpenAPI 3 (Swagger) Documentation
 * 
 * This single file contains:
 * - Main Spring Boot application class
 * - REST Controllers with comprehensive API endpoints
 * - Data models with validation annotations
 * - OpenAPI configuration and documentation annotations
 * 
 * Access the Swagger UI at: http://localhost:8080/swagger-ui.html
 * Access the OpenAPI JSON at: http://localhost:8080/v3/api-docs
 */
@SpringBootApplication
@OpenAPIDefinition(
    info = @Info(
        title = "Spring Boot OpenAPI Demo API",
        version = "1.0.0",
        description = "A comprehensive REST API demonstrating OpenAPI 3 documentation with springdoc-openapi",
        contact = @Contact(
            name = "API Support",
            email = "support@example.com",
            url = "https://example.com/support"
        ),
        license = @License(
            name = "MIT License",
            url = "https://opensource.org/licenses/MIT"
        )
    )
)
public class SpringBootOpenApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringBootOpenApiApplication.class, args);
        System.out.println("\n=== Spring Boot OpenAPI Demo Started ===");
        System.out.println("Swagger UI: http://localhost:8080/swagger-ui.html");
        System.out.println("OpenAPI JSON: http://localhost:8080/v3/api-docs");
        System.out.println("OpenAPI YAML: http://localhost:8080/v3/api-docs.yaml");
        System.out.println("==========================================\n");
    }

    // ===== DATA MODELS =====

    /**
     * User data model with validation annotations
     */
    public static class User {
        private Long id;
        
        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
        private String name;
        
        @NotBlank(message = "Email is required")
        @Email(message = "Email should be valid")
        private String email;
        
        @Size(max = 200, message = "Bio cannot exceed 200 characters")
        private String bio;
        
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        // Constructors
        public User() {
            this.createdAt = LocalDateTime.now();
            this.updatedAt = LocalDateTime.now();
        }

        public User(String name, String email, String bio) {
            this();
            this.name = name;
            this.email = email;
            this.bio = bio;
        }

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public String getName() { return name; }
        public void setName(String name) { 
            this.name = name; 
            this.updatedAt = LocalDateTime.now();
        }
        
        public String getEmail() { return email; }
        public void setEmail(String email) { 
            this.email = email; 
            this.updatedAt = LocalDateTime.now();
        }
        
        public String getBio() { return bio; }
        public void setBio(String bio) { 
            this.bio = bio; 
            this.updatedAt = LocalDateTime.now();
        }
        
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
        
        public LocalDateTime getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    }

    /**
     * Product data model
     */
    public static class Product {
        private Long id;
        
        @NotBlank(message = "Product name is required")
        private String name;
        
        private String description;
        
        @NotNull(message = "Price is required")
        private Double price;
        
        private String category;
        private boolean available;
        private LocalDateTime createdAt;

        // Constructors
        public Product() {
            this.createdAt = LocalDateTime.now();
            this.available = true;
        }

        public Product(String name, String description, Double price, String category) {
            this();
            this.name = name;
            this.description = description;
            this.price = price;
            this.category = category;
        }

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        public Double getPrice() { return price; }
        public void setPrice(Double price) { this.price = price; }
        
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        
        public boolean isAvailable() { return available; }
        public void setAvailable(boolean available) { this.available = available; }
        
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    }

    /**
     * API Response wrapper
     */
    public static class ApiResponseWrapper<T> {
        private boolean success;
        private String message;
        private T data;
        private LocalDateTime timestamp;

        public ApiResponseWrapper(boolean success, String message, T data) {
            this.success = success;
            this.message = message;
            this.data = data;
            this.timestamp = LocalDateTime.now();
        }

        // Getters and Setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        
        public T getData() { return data; }
        public void setData(T data) { this.data = data; }
        
        public LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    }

    // ===== REST CONTROLLERS =====

    /**
     * User Management REST Controller
     */
    @RestController
    @RequestMapping("/api/users")
    @Tag(name = "User Management", description = "Operations related to user management")
    public static class UserController {
        
        private final Map<Long, User> users = new ConcurrentHashMap<>();
        private final AtomicLong userIdGenerator = new AtomicLong(1);

        public UserController() {
            // Initialize with sample data
            User user1 = new User("John Doe", "john.doe@example.com", "Software Developer");
            user1.setId(userIdGenerator.getAndIncrement());
            users.put(user1.getId(), user1);

            User user2 = new User("Jane Smith", "jane.smith@example.com", "Product Manager");
            user2.setId(userIdGenerator.getAndIncrement());
            users.put(user2.getId(), user2);
        }

        @Operation(
            summary = "Get all users",
            description = "Retrieve a list of all users in the system"
        )
        @ApiResponses(value = {
            @ApiResponse(
                responseCode = "200",
                description = "Successfully retrieved users",
                content = @Content(schema = @Schema(implementation = ApiResponseWrapper.class))
            )
        })
        @GetMapping
        public ResponseEntity<ApiResponseWrapper<List<User>>> getAllUsers() {
            List<User> userList = new ArrayList<>(users.values());
            return ResponseEntity.ok(
                new ApiResponseWrapper<>(true, "Users retrieved successfully", userList)
            );
        }

        @Operation(
            summary = "Get user by ID",
            description = "Retrieve a specific user by their unique identifier"
        )
        @ApiResponses(value = {
            @ApiResponse(
                responseCode = "200",
                description = "User found",
                content = @Content(schema = @Schema(implementation = ApiResponseWrapper.class))
            ),
            @ApiResponse(
                responseCode = "404",
                description = "User not found"
            )
        })
        @GetMapping("/{id}")
        public ResponseEntity<ApiResponseWrapper<User>> getUserById(
            @Parameter(description = "User ID", required = true)
            @PathVariable Long id
        ) {
            User user = users.get(id);
            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponseWrapper<>(false, "User not found", null));
            }
            return ResponseEntity.ok(
                new ApiResponseWrapper<>(true, "User retrieved successfully", user)
            );
        }

        @Operation(
            summary = "Create a new user",
            description = "Create a new user in the system"
        )
        @ApiResponses(value = {
            @ApiResponse(
                responseCode = "201",
                description = "User created successfully",
                content = @Content(schema = @Schema(implementation = ApiResponseWrapper.class))
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Invalid input data"
            )
        })
        @PostMapping
        public ResponseEntity<ApiResponseWrapper<User>> createUser(
            @Parameter(description = "User data", required = true)
            @Valid @RequestBody User user
        ) {
            user.setId(userIdGenerator.getAndIncrement());
            users.put(user.getId(), user);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponseWrapper<>(true, "User created successfully", user));
        }

        @Operation(
            summary = "Update an existing user",
            description = "Update user information by ID"
        )
        @ApiResponses(value = {
            @ApiResponse(
                responseCode = "200",
                description = "User updated successfully"
            ),
            @ApiResponse(
                responseCode = "404",
                description = "User not found"
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Invalid input data"
            )
        })
        @PutMapping("/{id}")
        public ResponseEntity<ApiResponseWrapper<User>> updateUser(
            @Parameter(description = "User ID", required = true)
            @PathVariable Long id,
            @Parameter(description = "Updated user data", required = true)
            @Valid @RequestBody User updatedUser
        ) {
            User existingUser = users.get(id);
            if (existingUser == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponseWrapper<>(false, "User not found", null));
            }
            
            updatedUser.setId(id);
            updatedUser.setCreatedAt(existingUser.getCreatedAt());
            users.put(id, updatedUser);
            
            return ResponseEntity.ok(
                new ApiResponseWrapper<>(true, "User updated successfully", updatedUser)
            );
        }

        @Operation(
            summary = "Delete a user",
            description = "Remove a user from the system by ID"
        )
        @ApiResponses(value = {
            @ApiResponse(
                responseCode = "200",
                description = "User deleted successfully"
            ),
            @ApiResponse(
                responseCode = "404",
                description = "User not found"
            )
        })
        @DeleteMapping("/{id}")
        public ResponseEntity<ApiResponseWrapper<Void>> deleteUser(
            @Parameter(description = "User ID", required = true)
            @PathVariable Long id
        ) {
            User user = users.remove(id);
            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponseWrapper<>(false, "User not found", null));
            }
            return ResponseEntity.ok(
                new ApiResponseWrapper<>(true, "User deleted successfully", null)
            );
        }
    }

    /**
     * Product Management REST Controller
     */
    @RestController
    @RequestMapping("/api/products")
    @Tag(name = "Product Management", description = "Operations related to product management")
    public static class ProductController {
        
        private final Map<Long, Product> products = new ConcurrentHashMap<>();
        private final AtomicLong productIdGenerator = new AtomicLong(1);

        public ProductController() {
            // Initialize with sample data
            Product product1 = new Product("Laptop", "High-performance laptop", 999.99, "Electronics");
            product1.setId(productIdGenerator.getAndIncrement());
            products.put(product1.getId(), product1);

            Product product2 = new Product("Coffee Mug", "Ceramic coffee mug", 12.99, "Kitchen");
            product2.setId(productIdGenerator.getAndIncrement());
            products.put(product2.getId(), product2);
        }

        @Operation(
            summary = "Get all products",
            description = "Retrieve a list of all products, optionally filtered by category"
        )
        @GetMapping
        public ResponseEntity<ApiResponseWrapper<List<Product>>> getAllProducts(
            @Parameter(description = "Filter by category")
            @RequestParam(required = false) String category
        ) {
            List<Product> productList = products.values().stream()
                .filter(product -> category == null || category.equals(product.getCategory()))
                .toList();
            
            return ResponseEntity.ok(
                new ApiResponseWrapper<>(true, "Products retrieved successfully", productList)
            );
        }

        @Operation(
            summary = "Get product by ID",
            description = "Retrieve a specific product by its unique identifier"
        )
        @GetMapping("/{id}")
        public ResponseEntity<ApiResponseWrapper<Product>> getProductById(
            @Parameter(description = "Product ID", required = true)
            @PathVariable Long id
        ) {
            Product product = products.get(id);
            if (product == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponseWrapper<>(false, "Product not found", null));
            }
            return ResponseEntity.ok(
                new ApiResponseWrapper<>(true, "Product retrieved successfully", product)
            );
        }

        @Operation(
            summary = "Create a new product",
            description = "Add a new product to the catalog"
        )
        @PostMapping
        public ResponseEntity<ApiResponseWrapper<Product>> createProduct(
            @Parameter(description = "Product data", required = true)
            @Valid @RequestBody Product product
        ) {
            product.setId(productIdGenerator.getAndIncrement());
            products.put(product.getId(), product);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponseWrapper<>(true, "Product created successfully", product));
        }

        @Operation(
            summary = "Update product availability",
            description = "Toggle product availability status"
        )
        @PatchMapping("/{id}/availability")
        public ResponseEntity<ApiResponseWrapper<Product>> updateProductAvailability(
            @Parameter(description = "Product ID", required = true)
            @PathVariable Long id,
            @Parameter(description = "Availability status", required = true)
            @RequestParam boolean available
        ) {
            Product product = products.get(id);
            if (product == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponseWrapper<>(false, "Product not found", null));
            }
            
            product.setAvailable(available);
            return ResponseEntity.ok(
                new ApiResponseWrapper<>(true, "Product availability updated", product)
            );
        }
    }

    /**
     * Health Check and System Information Controller
     */
    @RestController
    @RequestMapping("/api/system")
    @Tag(name = "System", description = "System health and information endpoints")
    public static class SystemController {

        @Operation(
            summary = "Health check",
            description = "Check if the API is running and healthy"
        )
        @GetMapping("/health")
        public ResponseEntity<ApiResponseWrapper<Map<String, Object>>> healthCheck() {
            Map<String, Object> healthInfo = new HashMap<>();
            healthInfo.put("status", "UP");
            healthInfo.put("timestamp", LocalDateTime.now());
            healthInfo.put("version", "1.0.0");
            healthInfo.put("uptime", System.currentTimeMillis());
            
            return ResponseEntity.ok(
                new ApiResponseWrapper<>(true, "System is healthy", healthInfo)
            );
        }

        @Operation(
            summary = "Get API information",
            description = "Retrieve information about the API"
        )
        @GetMapping("/info")
        public ResponseEntity<ApiResponseWrapper<Map<String, String>>> getApiInfo() {
            Map<String, String> apiInfo = new HashMap<>();
            apiInfo.put("name", "Spring Boot OpenAPI Demo");
            apiInfo.put("version", "1.0.0");
            apiInfo.put("description", "Demo API with OpenAPI 3 documentation");
            apiInfo.put("swagger-ui", "/swagger-ui.html");
            apiInfo.put("openapi-json", "/v3/api-docs");
            apiInfo.put("openapi-yaml", "/v3/api-docs.yaml");
            
            return ResponseEntity.ok(
                new ApiResponseWrapper<>(true, "API information retrieved", apiInfo)
            );
        }
    }
}
