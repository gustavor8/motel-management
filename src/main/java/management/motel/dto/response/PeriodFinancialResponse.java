package management.motel.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Financial metrics and occupancy summary for a selected period range")
public class PeriodFinancialResponse {

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
    @Schema(description = "Effective start date/time of the filtered period", example = "01/08/2026 00:00:00")
    private LocalDateTime startDate;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
    @Schema(description = "Effective end date/time of the filtered period", example = "31/08/2026 23:59:59")
    private LocalDateTime endDate;

    @Schema(description = "Total closed rentals within period", example = "45")
    private Long closedRentalsCount;

    @Schema(description = "Total active/in-progress rentals started within period", example = "3")
    private Long activeRentalsCount;

    @Schema(description = "Total rentals count within period", example = "48")
    private Long totalRentalsCount;

    @Schema(description = "Total revenue collected from closed rentals in period", example = "8500.00")
    private BigDecimal totalRevenue;

    @Schema(description = "Room rate revenue earned in period", example = "6800.00")
    private BigDecimal roomRevenue;

    @Schema(description = "Minibar and product consumption revenue earned in period", example = "1700.00")
    private BigDecimal consumptionRevenue;

    @Schema(description = "Total discounts granted in period", example = "150.00")
    private BigDecimal totalDiscounts;

    @Schema(description = "Average ticket value per closed rental in period", example = "188.89")
    private BigDecimal averageTicket;

    @Schema(description = "Total shifts opened/active within period", example = "12")
    private Long totalShiftsCount;

    @Schema(description = "Financial revenue breakdown by rental modality")
    private List<RentalTypeFinancialResponse> revenueByRentalType;

    @Schema(description = "Daily aggregated financial summary for each day in period")
    private List<DailyFinancialResponse> dailyBreakdown;
}
