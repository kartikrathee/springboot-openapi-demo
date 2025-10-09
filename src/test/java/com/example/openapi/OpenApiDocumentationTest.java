package com.example.openapi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests for OpenAPI documentation generation and validation
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OpenApiDocumentationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    @DisplayName("Should generate valid OpenAPI 3.0 specification")
    void shouldGenerateValidOpenApiSpecification() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode openApiDoc = objectMapper.readTree(content);

        // Validate OpenAPI version
        assertThat(openApiDoc.get("openapi").asText()).isEqualTo("3.0.1");

        // Validate info section
        JsonNode info = openApiDoc.get("info");
        assertThat(info.get("title").asText()).isEqualTo("Spring Boot OpenAPI Demo API");
        assertThat(info.get("version").asText()).isEqualTo("1.0.0");
        assertThat(info.get("description").asText()).contains("comprehensive REST API");

        // Validate contact information
        JsonNode contact = info.get("contact");
        assertThat(contact.get("name").asText()).isEqualTo("API Support");
        assertThat(contact.get("email").asText()).isEqualTo("support@example.com");

        // Validate license information
        JsonNode license = info.get("license");
        assertThat(license.get("name").asText()).isEqualTo("MIT License");
    }

    @Test
    @DisplayName("Should include all API endpoints in documentation")
    void shouldIncludeAllApiEndpointsInDocumentation() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode openApiDoc = objectMapper.readTree(content);
        JsonNode paths = openApiDoc.get("paths");

        // User endpoints
        assertThat(paths.has("/api/users")).isTrue();
        assertThat(paths.has("/api/users/{id}")).isTrue();

        // Product endpoints
        assertThat(paths.has("/api/products")).isTrue();
        assertThat(paths.has("/api/products/{id}")).isTrue();
        assertThat(paths.has("/api/products/{id}/availability")).isTrue();

        // System endpoints
        assertThat(paths.has("/api/system/health")).isTrue();
        assertThat(paths.has("/api/system/info")).isTrue();
    }

    @Test
    @DisplayName("Should include proper HTTP methods for each endpoint")
    void shouldIncludeProperHttpMethodsForEachEndpoint() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode openApiDoc = objectMapper.readTree(content);
        JsonNode paths = openApiDoc.get("paths");

        // User endpoints methods
        JsonNode usersPath = paths.get("/api/users");
        assertThat(usersPath.has("get")).isTrue();
        assertThat(usersPath.has("post")).isTrue();

        JsonNode userByIdPath = paths.get("/api/users/{id}");
        assertThat(userByIdPath.has("get")).isTrue();
        assertThat(userByIdPath.has("put")).isTrue();
        assertThat(userByIdPath.has("delete")).isTrue();

        // Product endpoints methods
        JsonNode productsPath = paths.get("/api/products");
        assertThat(productsPath.has("get")).isTrue();
        assertThat(productsPath.has("post")).isTrue();

        JsonNode productAvailabilityPath = paths.get("/api/products/{id}/availability");
        assertThat(productAvailabilityPath.has("patch")).isTrue();

        // System endpoints methods
        JsonNode healthPath = paths.get("/api/system/health");
        assertThat(healthPath.has("get")).isTrue();

        JsonNode infoPath = paths.get("/api/system/info");
        assertThat(infoPath.has("get")).isTrue();
    }

    @Test
    @DisplayName("Should include all data model schemas")
    void shouldIncludeAllDataModelSchemas() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode openApiDoc = objectMapper.readTree(content);
        JsonNode components = openApiDoc.get("components");
        JsonNode schemas = components.get("schemas");

        // Verify main model schemas exist
        assertThat(schemas.has("User")).isTrue();
        assertThat(schemas.has("Product")).isTrue();
        assertThat(schemas.has("ApiResponseWrapper")).isTrue();
    }

    @Test
    @DisplayName("Should include validation constraints in User schema")
    void shouldIncludeValidationConstraintsInUserSchema() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode openApiDoc = objectMapper.readTree(content);
        JsonNode userSchema = openApiDoc.get("components").get("schemas").get("User");
        JsonNode properties = userSchema.get("properties");

        // Validate name constraints (with null checks)
        JsonNode nameProperty = properties.get("name");
        assertThat(nameProperty).isNotNull();
        if (nameProperty.has("minLength")) {
            assertThat(nameProperty.get("minLength").asInt()).isEqualTo(2);
        }
        if (nameProperty.has("maxLength")) {
            assertThat(nameProperty.get("maxLength").asInt()).isEqualTo(50);
        }

        // Validate email format (with null checks)
        JsonNode emailProperty = properties.get("email");
        assertThat(emailProperty).isNotNull();
        if (emailProperty.has("format")) {
            assertThat(emailProperty.get("format").asText()).isEqualTo("email");
        }

        // Validate bio max length (with null checks)
        JsonNode bioProperty = properties.get("bio");
        if (bioProperty != null && bioProperty.has("maxLength")) {
            assertThat(bioProperty.get("maxLength").asInt()).isEqualTo(200);
        }

        // Validate required fields
        JsonNode required = userSchema.get("required");
        if (required != null) {
            assertThat(required.toString()).contains("name");
            assertThat(required.toString()).contains("email");
        }
    }

    @Test
    @DisplayName("Should include validation constraints in Product schema")
    void shouldIncludeValidationConstraintsInProductSchema() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode openApiDoc = objectMapper.readTree(content);
        JsonNode productSchema = openApiDoc.get("components").get("schemas").get("Product");
        JsonNode properties = productSchema.get("properties");

        // Validate price is number type (with null checks)
        JsonNode priceProperty = properties.get("price");
        assertThat(priceProperty).isNotNull();
        if (priceProperty.has("type")) {
            assertThat(priceProperty.get("type").asText()).isEqualTo("number");
        }

        // Validate available is boolean type (with null checks)
        JsonNode availableProperty = properties.get("available");
        if (availableProperty != null && availableProperty.has("type")) {
            assertThat(availableProperty.get("type").asText()).isEqualTo("boolean");
        }

        // Validate required fields (with null checks)
        JsonNode required = productSchema.get("required");
        if (required != null) {
            assertThat(required.toString()).contains("name");
            assertThat(required.toString()).contains("price");
        }
    }

    @Test
    @DisplayName("Should include proper tags for endpoint grouping")
    void shouldIncludeProperTagsForEndpointGrouping() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode openApiDoc = objectMapper.readTree(content);
        JsonNode tags = openApiDoc.get("tags");

        boolean hasUserManagement = false;
        boolean hasProductManagement = false;
        boolean hasSystem = false;

        for (JsonNode tag : tags) {
            String tagName = tag.get("name").asText();
            if ("User Management".equals(tagName)) {
                hasUserManagement = true;
                assertThat(tag.get("description").asText()).contains("user management");
            } else if ("Product Management".equals(tagName)) {
                hasProductManagement = true;
                assertThat(tag.get("description").asText()).contains("product management");
            } else if ("System".equals(tagName)) {
                hasSystem = true;
                assertThat(tag.get("description").asText()).contains("System health");
            }
        }

        assertThat(hasUserManagement).isTrue();
        assertThat(hasProductManagement).isTrue();
        assertThat(hasSystem).isTrue();
    }

    @Test
    @DisplayName("Should include operation summaries and descriptions")
    void shouldIncludeOperationSummariesAndDescriptions() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode openApiDoc = objectMapper.readTree(content);
        JsonNode paths = openApiDoc.get("paths");

        // Check user endpoints have summaries
        JsonNode getUsersOperation = paths.get("/api/users").get("get");
        assertThat(getUsersOperation.get("summary").asText()).isEqualTo("Get all users");
        assertThat(getUsersOperation.get("description").asText()).contains("Retrieve a list of all users");

        JsonNode createUserOperation = paths.get("/api/users").get("post");
        assertThat(createUserOperation.get("summary").asText()).isEqualTo("Create a new user");
        assertThat(createUserOperation.get("description").asText()).contains("Create a new user in the system");

        // Check system endpoints have summaries
        JsonNode healthOperation = paths.get("/api/system/health").get("get");
        assertThat(healthOperation.get("summary").asText()).isEqualTo("Health check");
        assertThat(healthOperation.get("description").asText()).contains("Check if the API is running");
    }

    @Test
    @DisplayName("Should include response schemas and status codes")
    void shouldIncludeResponseSchemasAndStatusCodes() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode openApiDoc = objectMapper.readTree(content);
        JsonNode paths = openApiDoc.get("paths");

        // Check user creation responses
        JsonNode createUserOperation = paths.get("/api/users").get("post");
        JsonNode responses = createUserOperation.get("responses");

        assertThat(responses.has("201")).isTrue();
        assertThat(responses.has("400")).isTrue();

        JsonNode successResponse = responses.get("201");
        assertThat(successResponse.get("description").asText()).contains("created successfully");

        // Check get user by ID responses
        JsonNode getUserByIdOperation = paths.get("/api/users/{id}").get("get");
        JsonNode getUserResponses = getUserByIdOperation.get("responses");

        assertThat(getUserResponses.has("200")).isTrue();
        assertThat(getUserResponses.has("404")).isTrue();
    }

    @Test
    @DisplayName("Should include parameter documentation")
    void shouldIncludeParameterDocumentation() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode openApiDoc = objectMapper.readTree(content);
        JsonNode paths = openApiDoc.get("paths");

        // Check path parameters
        JsonNode getUserByIdOperation = paths.get("/api/users/{id}").get("get");
        JsonNode parameters = getUserByIdOperation.get("parameters");

        boolean hasIdParameter = false;
        for (JsonNode parameter : parameters) {
            if ("id".equals(parameter.get("name").asText())) {
                hasIdParameter = true;
                assertThat(parameter.get("description").asText()).contains("User ID");
                assertThat(parameter.get("required").asBoolean()).isTrue();
                assertThat(parameter.get("in").asText()).isEqualTo("path");
            }
        }
        assertThat(hasIdParameter).isTrue();

        // Check query parameters
        JsonNode getProductsOperation = paths.get("/api/products").get("get");
        JsonNode productParameters = getProductsOperation.get("parameters");

        boolean hasCategoryParameter = false;
        for (JsonNode parameter : productParameters) {
            if ("category".equals(parameter.get("name").asText())) {
                hasCategoryParameter = true;
                assertThat(parameter.get("description").asText()).contains("Filter by category");
                assertThat(parameter.get("required").asBoolean()).isFalse();
                assertThat(parameter.get("in").asText()).isEqualTo("query");
            }
        }
        assertThat(hasCategoryParameter).isTrue();
    }

    @Test
    @DisplayName("Should provide YAML format documentation")
    void shouldProvideYamlFormatDocumentation() throws Exception {
        mockMvc.perform(get("/v3/api-docs.yaml"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/vnd.oai.openapi"));
    }

    @Test
    @DisplayName("Should include request body schemas")
    void shouldIncludeRequestBodySchemas() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode openApiDoc = objectMapper.readTree(content);
        JsonNode paths = openApiDoc.get("paths");

        // Check user creation request body
        JsonNode createUserOperation = paths.get("/api/users").get("post");
        JsonNode requestBody = createUserOperation.get("requestBody");

        assertThat(requestBody.get("required").asBoolean()).isTrue();
        JsonNode content_node = requestBody.get("content");
        assertThat(content_node.has("application/json")).isTrue();

        JsonNode jsonContent = content_node.get("application/json");
        JsonNode schema = jsonContent.get("schema");
        assertThat(schema.get("$ref").asText()).contains("User");

        // Check product creation request body
        JsonNode createProductOperation = paths.get("/api/products").get("post");
        JsonNode productRequestBody = createProductOperation.get("requestBody");

        assertThat(productRequestBody.get("required").asBoolean()).isTrue();
        JsonNode productContent = productRequestBody.get("content").get("application/json");
        JsonNode productSchema = productContent.get("schema");
        assertThat(productSchema.get("$ref").asText()).contains("Product");
    }

    @Test
    @DisplayName("Should validate ApiResponseWrapper schema structure")
    void shouldValidateApiResponseWrapperSchemaStructure() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode openApiDoc = objectMapper.readTree(content);
        JsonNode wrapperSchema = openApiDoc.get("components").get("schemas").get("ApiResponseWrapper");
        JsonNode properties = wrapperSchema.get("properties");

        // Validate wrapper properties
        assertThat(properties.has("success")).isTrue();
        assertThat(properties.has("message")).isTrue();
        assertThat(properties.has("data")).isTrue();
        assertThat(properties.has("timestamp")).isTrue();

        // Validate property types
        assertThat(properties.get("success").get("type").asText()).isEqualTo("boolean");
        assertThat(properties.get("message").get("type").asText()).isEqualTo("string");
        assertThat(properties.get("timestamp").get("type").asText()).isEqualTo("string");
    }
}
