package management.motel.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Daily aggregated financial summary")
public class DailyFinancialResponse {

    @JsonFormat(pattern = "dd/MM/yyyy")
    @Schema(description = "Date of activity", example = "28/08/2026")
    private LocalDate date;

    @Schema(description = "Number of closed rentals on this date", example = "8")
    private Long closedRentalsCount;

    @Schema(description = "Total revenue on this date", example = "1200.00")
    private BigDecimal totalRevenue;

    @Schema(description = "Room revenue on this date", example = "950.00")
    private BigDecimal roomRevenue;

    @Schema(description = "Consumption revenue on this date", example = "250.00")
    private BigDecimal consumptionRevenue;
}
