package ai.axonios.identity.controller;

import ai.axonios.identity.config.TenantContext;
import ai.axonios.identity.domain.AppRole;
import ai.axonios.identity.dto.user.*;
import ai.axonios.identity.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Users", description = "BC: Identity & Access — Gestão de usuários (admin)")
@SecurityRequirement(name = "BearerAuth")
public class UserController {

    private final UserService userService;

    @GetMapping
    @Operation(summary = "Listar usuários do tenant")
    public ResponseEntity<PagedUsersResponse> listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) AppRole role) {
        UUID tenantId = resolveTenantId();
        return ResponseEntity.ok(userService.listUsers(tenantId, page, size, search, role));
    }

    @PostMapping
    @Operation(summary = "Convidar novo usuário para o tenant")
    public ResponseEntity<Void> inviteUser(@Valid @RequestBody InviteUserRequest request) {
        UUID tenantId = resolveTenantId();
        userService.inviteUser(tenantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Detalhes de um usuário")
    public ResponseEntity<UserDetailResponse> getUser(@PathVariable UUID userId) {
        UUID tenantId = resolveTenantId();
        return ResponseEntity.ok(userService.getUser(tenantId, userId));
    }

    @DeleteMapping("/{userId}")
    @Operation(summary = "Remover usuário do tenant")
    public ResponseEntity<Void> removeUser(@PathVariable UUID userId) {
        UUID tenantId = resolveTenantId();
        userService.removeUser(tenantId, userId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{userId}/role")
    @Operation(summary = "Alterar role de um usuário")
    public ResponseEntity<Void> changeUserRole(@PathVariable UUID userId,
                                              @Valid @RequestBody ChangeRoleRequest request) {
        UUID tenantId = resolveTenantId();
        userService.changeUserRole(tenantId, userId, request);
        return ResponseEntity.ok().build();
    }

    private static UUID resolveTenantId() {
        UUID fromContext = TenantContext.getTenantId();
        if (fromContext != null) return fromContext;
        throw new IllegalArgumentException("X-Tenant-Id é obrigatório para esta operação");
    }
}
