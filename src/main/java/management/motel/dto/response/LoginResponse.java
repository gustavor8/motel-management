package management.motel.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Authentication login response containing JWT Bearer token")
public class LoginResponse {

    @Schema(description = "JWT Access Token (3 minutes expiration)", example = "eyJhbGciOiJIUzI1NiJ9...")
    private String token;

    @Schema(description = "Token type", example = "Bearer")
    @Builder.Default
    private String tokenType = "Bearer";

    @Schema(description = "Access token expiration time in seconds (180s = 3 mins)", example = "180")
    @Builder.Default
    private long expiresIn = 180;

    @Schema(description = "Employee username", example = "admin")
    private String username;

    @Schema(description = "Employee full name", example = "System Administrator")
    private String name;
}
