package management.motel.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Role creation and update request")
public class RoleRequest {

    @NotBlank
    @Size(max = 50)
    @Schema(description = "Role code name in uppercase", example = "SUPERVISOR")
    private String name;

    @Size(max = 255)
    @Schema(description = "Description of permissions granted by role", example = "Floor supervisor role with inventory and override permissions")
    private String description;
}
