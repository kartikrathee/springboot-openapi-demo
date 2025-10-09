# Spring Boot OpenAPI 3 Integration with Comprehensive Test Coverage

This project demonstrates the complete integration of **springdoc-openapi** into a Spring Boot application with extensive test coverage, automatically generating OpenAPI 3 (Swagger) documentation for REST APIs.

## 🚀 Quick Start

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

### Run the Application

```bash
mvn spring-boot:run
```

### Access the Documentation

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs
- **OpenAPI YAML**: http://localhost:8080/v3/api-docs.yaml

## 📁 Project Structure

```
├── pom.xml                                         # Maven configuration
├── src/main/java/com/example/
│   └── SpringBootOpenApiApplication.java          # Complete application (single file)
├── src/main/resources/
│   └── application.properties                     # Configuration
├── src/test/java/com/example/                     # Comprehensive test suite
│   ├── SpringBootOpenApiApplicationTests.java    # Integration tests
│   ├── controller/                                # Controller unit tests
│   ├── openapi/                                   # OpenAPI documentation tests
│   └── model/                                     # Model validation tests
├── INTEGRATION_GUIDE.md                           # Detailed integration guide
├── TEST_COVERAGE.md                               # Test coverage documentation
└── README.md                                      # This file
```

## 🎯 Features

### Core Functionality

- ✅ **Single File Solution**: Complete Spring Boot application in one Java file
- ✅ **Automatic API Documentation**: springdoc-openapi scans `@RestController` mappings
- ✅ **Interactive Swagger UI**: Browse and test APIs directly from web interface
- ✅ **OpenAPI 3.0 Compliance**: Full OpenAPI 3.0 specification support
- ✅ **Bean Validation Integration**: Automatic constraint documentation

### API Endpoints

#### User Management (`/api/users`)

- `GET /api/users` - Get all users
- `GET /api/users/{id}` - Get user by ID
- `POST /api/users` - Create new user
- `PUT /api/users/{id}` - Update existing user
- `DELETE /api/users/{id}` - Delete user

#### Product Management (`/api/products`)

- `GET /api/products` - Get all products (with optional category filter)
- `GET /api/products/{id}` - Get product by ID
- `POST /api/products` - Create new product
- `PATCH /api/products/{id}/availability` - Update product availability

#### System Information (`/api/system`)

- `GET /api/system/health` - Health check endpoint
- `GET /api/system/info` - API information

## 🧪 Comprehensive Test Coverage

### Test Statistics

| Test Category         | Test Count | Coverage                      |
| --------------------- | ---------- | ----------------------------- |
| Integration Tests     | 35         | Full application flow         |
| Controller Unit Tests | 54         | Individual controller testing |
| OpenAPI Documentation | 15         | API spec validation           |
| Model Validation      | 32         | Data constraint testing       |
| **Total**             | **136**    | **Complete coverage**         |

### Test Categories

1. **Integration Tests** - End-to-end application testing
2. **Controller Unit Tests** - Isolated controller functionality
3. **OpenAPI Documentation Tests** - API specification validation
4. **Model Validation Tests** - Bean validation constraint testing

### Run Tests

```bash
# Run all tests
mvn test

# Run specific test categories
mvn test -Dtest=SpringBootOpenApiApplicationTests
mvn test -Dtest="*ControllerTest"
mvn test -Dtest=OpenApiDocumentationTest
mvn test -Dtest=ModelValidationTest
```

## 📚 Documentation

### OpenAPI Annotations Used

- `@OpenAPIDefinition` - Global API information
- `@Tag` - Controller grouping and description
- `@Operation` - Endpoint description and summary
- `@Parameter` - Parameter documentation
- `@ApiResponses` - Response documentation
- `@Schema` - Model schema information

### Configuration Features

- Custom Swagger UI paths and settings
- API documentation sorting and filtering
- Pretty JSON response formatting
- Comprehensive error handling

## 🔧 Key Implementation Details

### Single File Architecture

The entire application is contained in `SpringBootOpenApiApplication.java`:

- Main application class with `@SpringBootApplication`
- Static inner classes for data models (User, Product, ApiResponseWrapper)
- Static inner classes for REST controllers
- Comprehensive OpenAPI annotations

### Automatic Documentation Generation

springdoc-openapi automatically:

- Scans `@RestController` classes
- Generates OpenAPI 3.0 specification
- Creates interactive Swagger UI
- Supports Bean Validation annotations
- Handles generic types and complex models

### Validation Integration

- Bean validation with `@Valid`
- Custom validation messages
- Automatic error response documentation
- Constraint documentation in OpenAPI spec

## 🚦 Testing Approach

### Test Quality Features

- **Comprehensive Coverage**: All endpoints, models, and edge cases
- **Integration Testing**: Full application context testing
- **Unit Testing**: Isolated component testing
- **Documentation Testing**: OpenAPI specification validation
- **Validation Testing**: Bean validation constraint verification

### Testing Technologies

- **JUnit 5**: Core testing framework
- **Spring Boot Test**: Integration testing support
- **MockMvc**: Web layer testing
- **AssertJ**: Fluent assertions
- **Bean Validation**: Model constraint testing

## 🛠️ Development Commands

### Build and Run

```bash
# Clean and compile
mvn clean compile

# Run application
mvn spring-boot:run

# Package application
mvn package

# Run packaged JAR
java -jar target/springboot-openapi-demo-1.0.0.jar
```

### Testing

```bash
# Run all tests
mvn test

# Run tests with coverage
mvn test jacoco:report

# Generate test reports
mvn surefire-report:report
```

## 📖 Learning Resources

- **INTEGRATION_GUIDE.md** - Step-by-step integration guide
- **TEST_COVERAGE.md** - Detailed test coverage documentation
- [springdoc-openapi Documentation](https://springdoc.org/)
- [OpenAPI 3 Specification](https://swagger.io/specification/)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)

## 🎨 Sample API Calls

### Create a User

```bash
curl -X POST "http://localhost:8080/api/users" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Alice Johnson",
    "email": "alice@example.com",
    "bio": "UX Designer"
  }'
```

### Get All Users

```bash
curl -X GET "http://localhost:8080/api/users"
```

### Create a Product

```bash
curl -X POST "http://localhost:8080/api/products" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Smartphone",
    "description": "Latest model smartphone",
    "price": 699.99,
    "category": "Electronics"
  }'
```

### Health Check

```bash
curl -X GET "http://localhost:8080/api/system/health"
```

## 🔍 Key Benefits

1. **Automatic Documentation**: No manual API documentation maintenance
2. **Interactive Testing**: Built-in API testing interface
3. **Validation Integration**: Automatic constraint documentation
4. **Production Ready**: Comprehensive error handling and validation
5. **Extensive Testing**: 136 tests covering all functionality
6. **Single File Solution**: Easy to understand and deploy
7. **OpenAPI 3.0 Compliance**: Industry standard API specification

## 🚀 Production Considerations

- **Security**: Add authentication/authorization
- **Database**: Replace in-memory storage with persistent database
- **Monitoring**: Enable additional actuator endpoints
- **Performance**: Add caching and optimization
- **Deployment**: Configure for containerization

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Add comprehensive tests
4. Ensure all tests pass
5. Submit a pull request

---

**Note**: This project serves as a complete reference implementation for integrating OpenAPI 3 documentation into Spring Boot applications with comprehensive test coverage.
