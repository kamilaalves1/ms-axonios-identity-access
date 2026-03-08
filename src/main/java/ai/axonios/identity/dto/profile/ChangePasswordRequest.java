package ai.axonios.identity.dto.profile;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Requisição de alteração de senha (usuário autenticado)")
public class ChangePasswordRequest {

    @NotBlank
    @Schema(description = "Senha atual", requiredMode = Schema.RequiredMode.REQUIRED)
    private String currentPassword;

    @NotBlank
    @Size(min = 8)
    @Schema(description = "Nova senha", requiredMode = Schema.RequiredMode.REQUIRED)
    private String newPassword;
}
