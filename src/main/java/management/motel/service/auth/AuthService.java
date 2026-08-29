package management.motel.service.auth;

import lombok.RequiredArgsConstructor;
import management.motel.dto.request.LoginRequest;
import management.motel.dto.response.LoginResponse;
import management.motel.entity.Employee;
import management.motel.entity.Role;
import management.motel.exception.BusinessException;
import management.motel.security.JwtTokenProvider;
import management.motel.service.employee.ValidateEmployeeService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final ValidateEmployeeService validateEmployeeService;

    public ResponseEntity<LoginResponse> login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        Employee employee = validateEmployeeService.getActiveByUsername(request.getUsername());

        if (!employee.getActive()) {
            throw new BusinessException("Employee account is disabled");
        }

        return createAuthResponse(employee);
    }

    public ResponseEntity<LoginResponse> refreshToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank() || !tokenProvider.validateToken(refreshToken)) {
            throw new BusinessException("Invalid or expired refresh token");
        }

        String username = tokenProvider.getUsernameFromToken(refreshToken);
        Employee employee = validateEmployeeService.getActiveByUsername(username);

        if (!employee.getActive()) {
            throw new BusinessException("Employee account is disabled");
        }

        return createAuthResponse(employee);
    }

    public ResponseEntity<String> logout() {
        ResponseCookie cleanCookie = tokenProvider.createCleanRefreshTokenCookie();
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cleanCookie.toString())
                .body("Logout successful");
    }

    private ResponseEntity<LoginResponse> createAuthResponse(Employee employee) {
        Set<String> roleNames = employee.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        String accessToken = tokenProvider.generateAccessToken(employee.getUsername(), roleNames);
        String refreshToken = tokenProvider.generateRefreshToken(employee.getUsername());

        ResponseCookie cookie = tokenProvider.createRefreshTokenCookie(refreshToken);

        LoginResponse responseBody = LoginResponse.builder()
                .token(accessToken)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getAccessTokenExpirationSeconds())
                .username(employee.getUsername())
                .name(employee.getName())
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(responseBody);
    }
}
