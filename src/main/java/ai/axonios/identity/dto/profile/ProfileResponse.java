package ai.axonios.identity.dto.profile;

import ai.axonios.identity.domain.AppRole;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Perfil do usuário autenticado")
public class ProfileResponse {

    private UUID id;
    private UUID userId;
    private String displayName;
    private String email;
    private String phone;
    private String avatarUrl;
    private UUID tenantId;
    private AppRole role;
    private Instant createdAt;
    private Instant updatedAt;
}
