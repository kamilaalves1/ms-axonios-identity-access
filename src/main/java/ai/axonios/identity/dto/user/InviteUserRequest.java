package ai.axonios.identity.dto.user;

import ai.axonios.identity.domain.AppRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Requisição de convite de usuário para o tenant")
public class InviteUserRequest {

    @NotNull
    @Email
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @NotNull
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private AppRole role;

    @Schema(description = "Nome de exibição")
    private String displayName;
}
