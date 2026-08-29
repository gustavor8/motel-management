package management.motel.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.Set;

@Data
@Builder
@Schema(description = "Employee response detail (excludes password for security)")
public class EmployeeResponse {

    @Schema(description = "Employee ID", example = "1")
    private Long id;

    @Schema(description = "Employee full name", example = "John Doe")
    private String name;

    @Schema(description = "Unique employee username", example = "johndoe")
    private String username;

    @Schema(description = "Employee active state flag", example = "true")
    private Boolean active;

    @Schema(description = "Set of roles assigned to employee")
    private Set<RoleResponse> roles;
}
