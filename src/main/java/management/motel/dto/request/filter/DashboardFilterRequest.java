package management.motel.dto.request.filter;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Date range filter criteria for dashboard period indicators")
public class DashboardFilterRequest {

    @DateTimeFormat(pattern = "dd/MM/yyyy HH:mm")
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    @Schema(description = "Start date/time for period filtering (dd/MM/yyyy HH:mm or ISO format)", example = "01/08/2026 00:00")
    private LocalDateTime startDate;

    @DateTimeFormat(pattern = "dd/MM/yyyy HH:mm")
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    @Schema(description = "End date/time for period filtering (dd/MM/yyyy HH:mm or ISO format)", example = "31/08/2026 23:59")
    private LocalDateTime endDate;

    @DateTimeFormat(pattern = "dd/MM/yyyy HH:mm")
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    @Schema(description = "Alternative start date/time (dd/MM/yyyy HH:mm)", example = "01/08/2026 00:00")
    private LocalDateTime startFrom;

    @DateTimeFormat(pattern = "dd/MM/yyyy HH:mm")
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    @Schema(description = "Alternative end date/time (dd/MM/yyyy HH:mm)", example = "31/08/2026 23:59")
    private LocalDateTime startTo;

    @DateTimeFormat(pattern = "dd/MM/yyyy")
    @JsonFormat(pattern = "dd/MM/yyyy")
    @Schema(description = "Start date (dd/MM/yyyy)", example = "01/08/2026")
    private LocalDate initialDate;

    @DateTimeFormat(pattern = "dd/MM/yyyy")
    @JsonFormat(pattern = "dd/MM/yyyy")
    @Schema(description = "End date (dd/MM/yyyy)", example = "31/08/2026")
    private LocalDate finalDate;

    public LocalDateTime getEffectiveStartDate() {
        if (startDate != null) return startDate;
        if (startFrom != null) return startFrom;
        if (initialDate != null) return initialDate.atStartOfDay();
        return null;
    }

    public LocalDateTime getEffectiveEndDate() {
        LocalDateTime rawEnd = null;
        if (endDate != null) rawEnd = endDate;
        else if (startTo != null) rawEnd = startTo;
        else if (finalDate != null) rawEnd = finalDate.atTime(LocalTime.MAX);

        if (rawEnd != null && rawEnd.toLocalTime().equals(LocalTime.MIDNIGHT)) {
            return rawEnd.with(LocalTime.MAX);
        }
        return rawEnd;
    }
}
