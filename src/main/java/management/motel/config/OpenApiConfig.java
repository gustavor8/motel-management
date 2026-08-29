package management.motel.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import management.motel.exception.ApiErrorResponse;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Motel Management System API",
                version = "1.0.0",
                description = "RESTful API for Motel Operations Management including Suite Rental, Product Inventory, Shift Control, and Access Management.",
                contact = @Contact(name = "Development Team", email = "dev@motel.com")
        ),
        security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Enter JWT Bearer token"
)
public class OpenApiConfig {

    @Bean
    public OperationCustomizer customizeGlobalApiResponses() {
        return (operation, handlerMethod) -> {
            ApiResponses apiResponses = operation.getResponses();

            Schema<?> errorSchema = new Schema<ApiErrorResponse>().$ref("#/components/schemas/ApiErrorResponse");
            MediaType mediaType = new MediaType().schema(errorSchema);
            Content content = new Content().addMediaType(org.springframework.http.MediaType.APPLICATION_JSON_VALUE, mediaType);

            if (!apiResponses.containsKey("400")) {
                apiResponses.addApiResponse("400", new ApiResponse()
                        .description("Bad Request - Input validation error or business rule violation")
                        .content(content));
            }

            if (!apiResponses.containsKey("401")) {
                apiResponses.addApiResponse("401", new ApiResponse()
                        .description("Unauthorized - Authentication token missing or invalid")
                        .content(content));
            }

            if (!apiResponses.containsKey("403")) {
                apiResponses.addApiResponse("403", new ApiResponse()
                        .description("Forbidden - Insufficient permissions for operation")
                        .content(content));
            }

            if (!apiResponses.containsKey("404")) {
                apiResponses.addApiResponse("404", new ApiResponse()
                        .description("Not Found - Requested entity or resource does not exist")
                        .content(content));
            }

            if (!apiResponses.containsKey("500")) {
                apiResponses.addApiResponse("500", new ApiResponse()
                        .description("Internal Server Error - Unexpected server error")
                        .content(content));
            }

            return operation;
        };
    }
}

