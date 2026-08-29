package management.motel.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "Rental response detail with room stay breakdown, consumption, and discount")
public class RentalResponse {

    @Schema(description = "Rental ID", example = "1")
    private Long id;

    @Schema(description = "Suite door number", example = "101")
    private Integer suiteNumber;

    @Schema(description = "Suite ID", example = "1")
    private Long suiteId;

    @Schema(description = "Rental stay rate type (HOURLY, OVERNIGHT)", example = "HOURLY")
    private String rentalType;

    @Schema(description = "Base suite rate snapshot locked at start", example = "80.00")
    private BigDecimal baseRateAtStart;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    @Schema(description = "Start date and time formatted as dd/MM/yyyy HH:mm", example = "28/08/2026 20:00", type = "string")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    @Schema(description = "End date and time formatted as dd/MM/yyyy HH:mm", example = "28/08/2026 22:15", type = "string")
    private LocalDateTime endTime;

    @Schema(description = "Name of employee who checked-in the rental", example = "John Doe")
    private String rentedByName;

    @Schema(description = "Name of employee who checked-out the rental", example = "Jane Smith")
    private String closedByName;

    @Schema(description = "Shift ID where rental was started", example = "1")
    private Long shiftId;

    @Schema(description = "Shift ID where rental was closed", example = "2")
    private Long closingShiftId;

    @Schema(description = "Rental status code (IN_PROGRESS, FINISHED, CANCELLED)", example = "FINISHED")
    private String status;

    @Schema(description = "Room stay cost component in BRL", example = "240.00")
    private BigDecimal roomStayCost;

    @Schema(description = "Minibar/bar consumption cost component in BRL", example = "151.00")
    private BigDecimal consumptionTotal;

    @Schema(description = "Discount amount applied to rental in BRL", example = "20.00")
    private BigDecimal discountAmount;

    @Schema(description = "Total rental cost (room stay + consumption - discount) in BRL", example = "371.00")
    private BigDecimal totalValue;

    @Schema(description = "Rental consumption details and item list")
    private ConsumptionResponse consumption;
}
