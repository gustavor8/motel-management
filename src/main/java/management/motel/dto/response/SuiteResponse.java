package management.motel.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
@Schema(description = "Suite response detail")
public class SuiteResponse {

    @Schema(description = "Suite ID", example = "1")
    private Long id;

    @Schema(description = "Suite door number", example = "101")
    private Integer number;

    @Schema(description = "Suite type code", example = "LUXURY")
    private String type;

    @Schema(description = "Hourly rate in BRL", example = "120.00")
    private BigDecimal hourlyRate;

    @Schema(description = "Overnight stay rate in BRL", example = "350.00")
    private BigDecimal overnightRate;

    @Schema(description = "Current suite status code (AVAILABLE, OCCUPIED, CLEANING, MAINTENANCE)", example = "AVAILABLE")
    private String status;

    @Schema(description = "Suite description and features", example = "Luxury suite with hydro and sauna")
    private String description;

    @Schema(description = "Active state flag", example = "true")
    private Boolean active;
}
