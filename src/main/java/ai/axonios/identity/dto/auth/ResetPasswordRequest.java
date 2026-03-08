package ai.axonios.identity.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Requisição de redefinição de senha com token")
public class ResetPasswordRequest {

    @NotBlank
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String token;

    @NotBlank
    @Size(min = 8)
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String newPassword;
}
