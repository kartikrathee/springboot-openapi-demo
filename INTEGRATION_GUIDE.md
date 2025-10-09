# Spring Boot OpenAPI 3 Integration Guide

## Objective

Integrate springdoc-openapi into a Spring Boot project to automatically generate OpenAPI 3 (Swagger) documentation for REST APIs. The library will scan existing @RestController mappings and generate a full API specification viewable through an interactive UI.

## Prerequisites

- Java 17 or higher
- Maven 3.6+ or Gradle 6.8+
- Spring Boot 3.x (for springdoc-openapi v2.x)
- Basic understanding of Spring Boot and REST APIs

## Step 1: Add Dependencies

### Maven (pom.xml)

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.3.0</version>
</dependency>
```

### Gradle (build.gradle)

```gradle
implementation 'org.springdoc:springdoc-openapi-starter-webmvc-ui:2.3.0'
```

## Step 2: Configure Application Properties

Add the following configuration to `application.properties`:

```properties
# OpenAPI/Swagger Configuration
springdoc.api-docs.path=/v3/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.swagger-ui.operationsSorter=method
springdoc.swagger-ui.tagsSorter=alpha
springdoc.swagger-ui.tryItOutEnabled=true
springdoc.swagger-ui.filter=true

# Enable pretty printing of JSON responses
spring.jackson.serialization.indent-output=true
```

## Step 3: Add Global API Documentation

Annotate your main application class with `@OpenAPIDefinition`:

```java
@SpringBootApplication
@OpenAPIDefinition(
    info = @Info(
        title = "Your API Title",
        version = "1.0.0",
        description = "API description",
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
public class YourApplication {
    public static void main(String[] args) {
        SpringApplication.run(YourApplication.class, args);
    }
}
```

## Step 4: Document Your REST Controllers

### Basic Controller Documentation

```java
@RestController
@RequestMapping("/api/users")
@Tag(name = "User Management", description = "Operations related to user management")
public class UserController {

    @Operation(
        summary = "Get all users",
        description = "Retrieve a list of all users in the system"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved users",
            content = @Content(schema = @Schema(implementation = List.class))
        )
    })
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        // Implementation
    }

    @Operation(
        summary = "Get user by ID",
        description = "Retrieve a specific user by their unique identifier"
    )
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(
        @Parameter(description = "User ID", required = true)
        @PathVariable Long id
    ) {
        // Implementation
    }

    @Operation(summary = "Create a new user")
    @PostMapping
    public ResponseEntity<User> createUser(
        @Parameter(description = "User data", required = true)
        @Valid @RequestBody User user
    ) {
        // Implementation
    }
}
```

## Step 5: Document Data Models

Add validation and documentation annotations to your model classes:

```java
public class User {
    private Long id;

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
    @Schema(description = "User's full name", example = "John Doe")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Schema(description = "User's email address", example = "john.doe@example.com")
    private String email;

    @Schema(description = "User's biography", example = "Software Developer")
    private String bio;

    // Constructors, getters, and setters
}
```

## Step 6: Advanced Configuration (Optional)

### Custom OpenAPI Bean Configuration

```java
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Custom API")
                .version("1.0")
                .description("Custom API Description"))
            .servers(List.of(
                new Server().url("http://localhost:8080").description("Development server"),
                new Server().url("https://api.example.com").description("Production server")
            ));
    }
}
```

### Security Documentation

```java
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    bearerFormat = "JWT",
    scheme = "bearer"
)
@OpenAPIDefinition(
    info = @Info(title = "Secure API", version = "1.0"),
    security = @SecurityRequirement(name = "bearerAuth")
)
public class Application {
    // Application code
}
```

## Step 7: Key Annotations Reference

### Class-Level Annotations

- `@OpenAPIDefinition` - Global API information
- `@Tag` - Controller grouping and description
- `@SecurityScheme` - Security scheme definition

### Method-Level Annotations

- `@Operation` - Endpoint description and summary
- `@ApiResponses` - Multiple response documentation
- `@ApiResponse` - Single response documentation
- `@Parameter` - Parameter documentation

### Model-Level Annotations

- `@Schema` - Model and field documentation
- Bean validation annotations (`@NotNull`, `@Size`, `@Email`, etc.)

## Step 8: Access Points

Once your application is running, access the documentation at:

- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`
- **OpenAPI YAML**: `http://localhost:8080/v3/api-docs.yaml`

## Step 9: Testing Your API

### Using Swagger UI

1. Navigate to the Swagger UI URL
2. Browse available endpoints organized by tags
3. Click "Try it out" on any endpoint
4. Fill in required parameters
5. Execute the request and view the response

### Using curl

```bash
# Test health endpoint
curl -X GET "http://localhost:8080/api/system/health"

# Create a user
curl -X POST "http://localhost:8080/api/users" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "bio": "Developer"
  }'
```

## Best Practices

### 1. Consistent Response Structure

```java
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private LocalDateTime timestamp;

    // Constructors, getters, setters
}
```

### 2. Comprehensive Error Documentation

```java
@ApiResponses(value = {
    @ApiResponse(responseCode = "200", description = "Success"),
    @ApiResponse(responseCode = "400", description = "Bad Request"),
    @ApiResponse(responseCode = "404", description = "Not Found"),
    @ApiResponse(responseCode = "500", description = "Internal Server Error")
})
```

### 3. Parameter Validation

```java
@GetMapping("/users")
public ResponseEntity<List<User>> getUsers(
    @Parameter(description = "Page number", example = "0")
    @RequestParam(defaultValue = "0") @Min(0) int page,

    @Parameter(description = "Page size", example = "10")
    @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size
) {
    // Implementation
}
```

### 4. Group Related Endpoints

```java
@Tag(name = "User Management", description = "CRUD operations for users")
@Tag(name = "Product Catalog", description = "Product-related operations")
@Tag(name = "System", description = "System health and monitoring")
```

## Troubleshooting

### Common Issues

1. **Swagger UI not loading**

   - Verify the application started successfully
   - Check the URL: `http://localhost:8080/swagger-ui.html`
   - Ensure springdoc dependency is correctly added

2. **Missing endpoints in documentation**

   - Ensure controllers are annotated with `@RestController`
   - Check if controllers are in the component scan path
   - Verify methods are public and properly mapped

3. **Validation constraints not showing**
   - Add `spring-boot-starter-validation` dependency
   - Use `@Valid` annotation on request bodies
   - Ensure validation annotations are on model fields

### Configuration Issues

```properties
# If Swagger UI path conflicts
springdoc.swagger-ui.path=/api-docs

# If you need to exclude certain endpoints
springdoc.paths-to-exclude=/admin/**, /internal/**

# If you need to include only specific packages
springdoc.packages-to-scan=com.example.api
```

## Production Considerations

1. **Security**: Consider disabling Swagger UI in production
2. **Performance**: OpenAPI generation has minimal overhead
3. **Documentation**: Keep API documentation up-to-date
4. **Versioning**: Use proper API versioning strategies

```properties
# Disable Swagger UI in production
springdoc.swagger-ui.enabled=false
```

## Conclusion

This integration provides:

- ✅ Automatic API documentation generation
- ✅ Interactive testing interface
- ✅ OpenAPI 3.0 compliance
- ✅ Bean validation integration
- ✅ Minimal configuration required
- ✅ Production-ready setup

The springdoc-openapi library automatically scans your Spring Boot application, discovers all `@RestController` mappings, and generates comprehensive OpenAPI 3 documentation accessible through an interactive Swagger UI interface.
