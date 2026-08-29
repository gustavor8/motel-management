package management.motel.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Financial summary for active shift")
public class ActiveShiftFinancialResponse {

    @Schema(description = "Whether there is an open shift currently", example = "true")
    private Boolean hasActiveShift;

    @Schema(description = "Active shift ID", example = "1")
    private Long shiftId;

    @Schema(description = "Username of employee on duty", example = "receptionist1")
    private String employeeUsername;

    @Schema(description = "Full name of employee on duty", example = "Maria Receptionist")
    private String employeeName;

    @Schema(description = "Date and time when shift opened")
    private LocalDateTime startDateTime;

    @Schema(description = "Count of completed rentals in this shift", example = "5")
    private Long closedRentalsCount;

    @Schema(description = "Count of currently ongoing active rentals in this shift", example = "3")
    private Long activeRentalsCount;

    @Schema(description = "Total revenue collected in this shift", example = "750.50")
    private BigDecimal totalRevenue;

    @Schema(description = "Room stay revenue component", example = "600.00")
    private BigDecimal roomRevenue;

    @Schema(description = "Minibar/consumption revenue component", example = "150.50")
    private BigDecimal consumptionRevenue;
}
