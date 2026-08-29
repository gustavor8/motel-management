package management.motel.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "Suite creation and update request")
public class SuiteRequest {

    @NotNull
    @Positive
    @Schema(description = "Suite door number", example = "101")
    private Integer number;

    @NotNull
    @Schema(description = "ID of suite type (from lookup suite_types)", example = "2")
    private Long typeId;

    @NotNull
    @Positive
    @Schema(description = "Hourly rate in BRL", example = "120.00")
    private BigDecimal hourlyRate;

    @NotNull
    @Positive
    @Schema(description = "Overnight stay rate in BRL", example = "350.00")
    private BigDecimal overnightRate;

    @Size(max = 500)
    @Schema(description = "Detailed suite description and features", example = "Luxury suite with hydro, sauna and heated pool")
    private String description;
}
