package management.motel.dto.request.filter;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "Criteria filter parameters for suites query")
public class SuiteFilterRequest {

    @Positive
    @Schema(description = "Filter by suite door number", example = "101")
    private Integer number;

    @Schema(description = "Filter by suite type ID", example = "1")
    private Long typeId;

    @Schema(description = "Filter by suite type code (STANDARD, LUXURY, PREMIUM)", example = "LUXURY")
    private String typeCode;

    @Positive
    @Schema(description = "Filter by minimum hourly rate", example = "50.00")
    private BigDecimal minHourlyRate;

    @Positive
    @Schema(description = "Filter by maximum hourly rate", example = "200.00")
    private BigDecimal maxHourlyRate;

    @Schema(description = "Filter by suite status ID", example = "1")
    private Long statusId;

    @Schema(description = "Filter by suite status code (AVAILABLE, OCCUPIED, CLEANING, MAINTENANCE)", example = "AVAILABLE")
    private String statusCode;

    @Size(max = 500)
    @Schema(description = "Filter by description (partial match)", example = "hydro")
    private String description;

    @Schema(description = "Filter by active state (true/false)", example = "true")
    private Boolean active;
}
