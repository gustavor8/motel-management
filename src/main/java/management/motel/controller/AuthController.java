package management.motel.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import management.motel.dto.request.LoginRequest;
import management.motel.dto.response.LoginResponse;
import management.motel.service.auth.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Endpoints for employee login, token refresh, and logout with HttpOnly cookies")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Login employee", description = "Authenticates an employee, returns 3-min JWT access token and sets 1-hr HttpOnly refresh cookie")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh JWT access token", description = "Uses HttpOnly refreshToken cookie to generate a new 3-min access token and updates cookie")
    public ResponseEntity<LoginResponse> refresh(@CookieValue(name = "refreshToken", required = false) String refreshToken) {
        return authService.refreshToken(refreshToken);
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout employee", description = "Clears HttpOnly refresh token cookie")
    public ResponseEntity<String> logout() {
        return authService.logout();
    }
}
