package management.motel.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "Shift response detail with cash register balance reconciliation")
public class ShiftResponse {

    @Schema(description = "Shift ID", example = "1")
    private Long id;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    @Schema(description = "Start date and time formatted as dd/MM/yyyy HH:mm", example = "28/08/2026 14:00", type = "string")
    private LocalDateTime startDateTime;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    @Schema(description = "End date and time formatted as dd/MM/yyyy HH:mm", example = "28/08/2026 22:00", type = "string")
    private LocalDateTime endDateTime;

    @Schema(description = "Name of employee working during shift", example = "John Doe")
    private String employeeName;

    @Schema(description = "ID of employee working during shift", example = "1")
    private Long employeeId;

    @Schema(description = "Shift status code (OPEN, CLOSED)", example = "OPEN")
    private String status;

    @Schema(description = "Shift notes", example = "Shift running normally")
    private String notes;

    @Schema(description = "Expected balance calculated from shift rentals in BRL", example = "1250.00")
    private BigDecimal expectedBalance;

    @Schema(description = "Declared balance provided by employee at shift close in BRL", example = "1250.00")
    private BigDecimal declaredBalance;

    @Schema(description = "Balance difference (declaredBalance - expectedBalance) in BRL", example = "0.00")
    private BigDecimal balanceDifference;
}
