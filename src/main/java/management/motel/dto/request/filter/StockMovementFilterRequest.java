package management.motel.dto.request.filter;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
@Schema(description = "Criteria filter parameters for stock movements query")
public class StockMovementFilterRequest {

    @Schema(description = "Filter by product ID", example = "1")
    private Long productId;

    @Schema(description = "Filter by movement type ID", example = "1")
    private Long typeId;

    @Schema(description = "Filter by movement type code (ENTRY, EXIT)", example = "ENTRY")
    private String typeCode;

    @Schema(description = "Filter by employee ID", example = "1")
    private Long employeeId;

    @DateTimeFormat(pattern = "dd/MM/yyyy HH:mm")
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    @Schema(description = "Filter movements on or after date/time", example = "01/08/2026 00:00", type = "string")
    private LocalDateTime fromDate;

    @DateTimeFormat(pattern = "dd/MM/yyyy HH:mm")
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    @Schema(description = "Filter movements on or before date/time", example = "31/08/2026 23:59", type = "string")
    private LocalDateTime toDate;
}
