package ai.axonios.identity.dto.user;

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
@Schema(description = "Detalhes de um usuário")
public class UserDetailResponse {

    private UUID id;
    private String email;
    private String displayName;
    private String avatarUrl;
    private AppRole role;
    private Instant lastLogin;
    private Instant createdAt;
}
