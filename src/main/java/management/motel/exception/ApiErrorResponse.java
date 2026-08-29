package management.motel.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Standardized API Error Response")
public class ApiErrorResponse {

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
    @Schema(description = "Timestamp of the error", example = "28/08/2026 22:45:00")
    private LocalDateTime timestamp;

    @Schema(description = "HTTP Status Code", example = "400")
    private Integer status;

    @Schema(description = "HTTP Error Reason", example = "BAD_REQUEST")
    private String error;

    @Schema(description = "Detailed error message", example = "Suite #101 is not AVAILABLE")
    private String message;

    @Schema(description = "Request URI path", example = "/api/rentals")
    private String path;

    @Schema(description = "Map of field validation errors")
    private Map<String, String> fieldErrors;
}
