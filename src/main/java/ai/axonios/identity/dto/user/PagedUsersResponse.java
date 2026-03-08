package ai.axonios.identity.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Resposta paginada de listagem de usuários")
public class PagedUsersResponse {

    private List<UserDetailResponse> content;
    private long totalElements;
    private int totalPages;
    private int page;
    private int size;
}
