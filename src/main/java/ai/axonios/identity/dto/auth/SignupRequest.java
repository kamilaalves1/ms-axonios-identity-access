package ai.axonios.identity.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Requisição de cadastro de novo usuário")
public class SignupRequest {

    @NotBlank
    @Size(max = 100)
    @Schema(example = "João Silva", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @NotBlank
    @Email
    @Size(max = 255)
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @NotBlank
    @Size(min = 8, max = 128)
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;
}
