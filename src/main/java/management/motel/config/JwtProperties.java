package management.motel.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@Configuration
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    @NotBlank(message = "JWT secret must be configured in application.yml")
    private String secret;

    @NotNull(message = "JWT access-token-expiration must be configured in application.yml")
    private Long accessTokenExpiration;

    @NotNull(message = "JWT refresh-token-expiration must be configured in application.yml")
    private Long refreshTokenExpiration;

    @NotBlank(message = "JWT cookie-name must be configured in application.yml")
    private String cookieName;
}
