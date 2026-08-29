package management.motel.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Historical audit revision log entry with generic strongly-typed entity snapshot")
public class AuditRevisionResponse<T> {

    @Schema(description = "Revision ID", example = "42")
    private Long revisionId;

    @Schema(description = "Date and time when change occurred")
    private LocalDateTime revisionTimestamp;

    @Schema(description = "Username of employee who performed the modification", example = "admin")
    private String username;

    @Schema(description = "Revision type: ADD (Created), MOD (Modified), DEL (Deleted)", example = "MOD")
    private String revisionType;

    @Schema(description = "Historical state snapshot of the entity at this revision")
    private T entityData;
}
