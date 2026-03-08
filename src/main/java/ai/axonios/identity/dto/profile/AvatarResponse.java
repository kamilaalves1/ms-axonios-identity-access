package ai.axonios.identity.dto.profile;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Resposta com URL do avatar após upload")
public class AvatarResponse {

    @Schema(description = "URL do avatar")
    private String avatarUrl;
}
