package management.motel.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "Role response detail")
public class RoleResponse {

    @Schema(description = "Role ID", example = "1")
    private Long id;

    @Schema(description = "Role name code", example = "ADMIN")
    private String name;

    @Schema(description = "Role description", example = "System administrator with full permissions")
    private String description;
}
