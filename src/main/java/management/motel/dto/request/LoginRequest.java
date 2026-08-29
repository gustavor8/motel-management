package management.motel.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Authentication login request credentials")
public class LoginRequest {

    @NotBlank
    @Schema(description = "Registered employee username", example = "admin")
    private String username;

    @NotBlank
    @Schema(description = "Employee raw password", example = "admin123")
    private String password;
}
