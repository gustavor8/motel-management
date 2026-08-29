package management.motel.dto.request.filter;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
@Schema(description = "Criteria filter parameters for shifts query")
public class ShiftFilterRequest {

    @Schema(description = "Filter by employee ID responsible for shift", example = "1")
    private Long employeeId;

    @Schema(description = "Filter by shift status ID", example = "1")
    private Long statusId;

    @Schema(description = "Filter by shift status code (OPEN, CLOSED)", example = "OPEN")
    private String statusCode;

    @DateTimeFormat(pattern = "dd/MM/yyyy HH:mm")
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    @Schema(description = "Filter shifts started on or after date/time", example = "28/08/2026 00:00", type = "string")
    private LocalDateTime startFrom;

    @DateTimeFormat(pattern = "dd/MM/yyyy HH:mm")
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    @Schema(description = "Filter shifts started on or before date/time", example = "29/08/2026 23:59", type = "string")
    private LocalDateTime startTo;
}
