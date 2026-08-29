package management.motel.dto.request.filter;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
@Schema(description = "Criteria filter parameters for rentals query")
public class RentalFilterRequest {

    @Schema(description = "Filter by suite ID", example = "1")
    private Long suiteId;

    @Schema(description = "Filter by suite number", example = "101")
    private Integer suiteNumber;

    @Schema(description = "Filter by ID of employee who checked-in", example = "1")
    private Long rentedById;

    @Schema(description = "Filter by ID of employee who checked-out", example = "2")
    private Long closedById;

    @Schema(description = "Filter by shift ID", example = "10")
    private Long shiftId;

    @Schema(description = "Filter by rental status ID", example = "1")
    private Long statusId;

    @Schema(description = "Filter by rental status code (IN_PROGRESS, FINISHED, CANCELLED)", example = "IN_PROGRESS")
    private String statusCode;

    @DateTimeFormat(pattern = "dd/MM/yyyy HH:mm")
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    @Schema(description = "Filter rentals started on or after date/time", example = "28/08/2026 00:00", type = "string")
    private LocalDateTime startFrom;

    @DateTimeFormat(pattern = "dd/MM/yyyy HH:mm")
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    @Schema(description = "Filter rentals started on or before date/time", example = "29/08/2026 23:59", type = "string")
    private LocalDateTime startTo;
}
