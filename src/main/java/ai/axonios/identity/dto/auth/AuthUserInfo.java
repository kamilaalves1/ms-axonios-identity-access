package ai.axonios.identity.dto.auth;

import ai.axonios.identity.domain.AppRole;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Informações do usuário no token de autenticação")
public class AuthUserInfo {

    @Schema(description = "ID do usuário")
    private UUID id;

    @Schema(description = "Email")
    private String email;

    @Schema(description = "Nome de exibição")
    private String displayName;

    @Schema(description = "URL do avatar")
    private String avatarUrl;

    @Schema(description = "ID do tenant")
    private UUID tenantId;

    @Schema(description = "Role do usuário")
    private AppRole role;
}
