package ai.axonios.identity.dto.user;

import ai.axonios.identity.domain.AppRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Requisição de alteração de role do usuário")
public class ChangeRoleRequest {

    @NotNull
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private AppRole role;
}
