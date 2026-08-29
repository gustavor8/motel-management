package management.motel.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Set;

@Data
@Schema(description = "Employee registration and update request")
public class EmployeeRequest {

    @NotBlank
    @Size(max = 150)
    @Schema(description = "Full name of employee", example = "John Doe")
    private String name;

    @NotBlank
    @Size(max = 100)
    @Schema(description = "Unique employee username", example = "johndoe")
    private String username;

    @NotBlank
    @Size(min = 6)
    @Schema(description = "Raw password (encrypted in DB with BCrypt)", example = "secret123")
    private String password;

    @NotEmpty
    @Schema(description = "Set of role IDs assigned to employee (references lookup roles table)", example = "[1, 2]")
    private Set<Long> roleIds;
}
