package management.motel.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Shift opening request")
public class ShiftRequest {

    @Schema(description = "Optional ID of employee responsible (defaults to authenticated logged-in user)", example = "1")
    private Long employeeId;

    @Schema(description = "Optional shift opening notes or remarks", example = "Night shift starting normally")
    private String notes;
}
