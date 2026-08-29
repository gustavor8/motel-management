package management.motel.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Real-time suite occupancy metrics")
public class OccupancyMetricsResponse {

    @Schema(description = "Total active suites count", example = "20")
    private Long totalSuites;

    @Schema(description = "Count of currently occupied suites", example = "8")
    private Long occupiedSuites;

    @Schema(description = "Count of available suites ready for check-in", example = "10")
    private Long availableSuites;

    @Schema(description = "Count of suites currently undergoing cleaning", example = "2")
    private Long cleaningSuites;

    @Schema(description = "Count of suites under maintenance", example = "0")
    private Long maintenanceSuites;

    @Schema(description = "Real-time occupancy percentage", example = "40.0")
    private Double occupancyPercentage;
}
