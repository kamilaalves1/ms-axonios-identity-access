package ai.axonios.identity.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Resposta de autenticação (login, signup, refresh)")
public class AuthResponse {

    @Schema(description = "Access token JWT")
    private String accessToken;

    @Schema(description = "Refresh token")
    private String refreshToken;

    @Schema(description = "Segundos até expiração do access token")
    private Long expiresIn;

    @Schema(description = "Dados do usuário autenticado")
    private AuthUserInfo user;
}
