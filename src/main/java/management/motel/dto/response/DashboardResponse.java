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
@Schema(description = "Operational and financial dashboard overview")
public class DashboardResponse {

    @Schema(description = "Real-time suite occupancy metrics")
    private OccupancyMetricsResponse occupancyMetrics;

    @Schema(description = "Financial summary for active shift")
    private ActiveShiftFinancialResponse activeShiftFinancials;

    @Schema(description = "Financial summary for the filtered date range (or default current period)")
    private PeriodFinancialResponse periodFinancials;

    @Schema(description = "Count of products requiring inventory replenishment", example = "3")
    private Long lowStockAlertsCount;
}
