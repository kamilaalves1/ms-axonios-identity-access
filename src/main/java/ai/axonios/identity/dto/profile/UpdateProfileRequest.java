package ai.axonios.identity.dto.profile;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Requisição de atualização de perfil")
public class UpdateProfileRequest {

    @Size(max = 100)
    @Schema(description = "Nome de exibição")
    private String displayName;

    @Size(max = 20)
    @Schema(description = "Telefone")
    private String phone;
}
