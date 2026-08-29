package management.motel.dto.request.filter;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Criteria filter parameters for employees query")
public class EmployeeFilterRequest {

    @Size(max = 150)
    @Schema(description = "Filter by employee name (partial match)", example = "John")
    private String name;

    @Size(max = 100)
    @Schema(description = "Filter by username (partial match)", example = "johndoe")
    private String username;

    @Schema(description = "Filter by active state (true/false)", example = "true")
    private Boolean active;

    @Schema(description = "Filter by role ID assigned to employee", example = "1")
    private Long roleId;
}
