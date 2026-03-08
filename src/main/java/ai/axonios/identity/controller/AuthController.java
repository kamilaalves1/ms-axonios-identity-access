package ai.axonios.identity.controller;

import ai.axonios.identity.config.TenantContext;
import ai.axonios.identity.dto.auth.*;
import ai.axonios.identity.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Auth", description = "BC: Identity & Access — Autenticação e sessão")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    @Operation(summary = "Registrar novo usuário")
    public ResponseEntity<AuthResponse> signup(@Valid @RequestBody SignupRequest request,
                                                @RequestHeader(value = "X-Tenant-Id", required = false) UUID tenantId) {
        UUID tid = tenantId != null ? tenantId : UUID.fromString("00000000-0000-0000-0000-000000000001");
        AuthResponse response = authService.signup(request, tid);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    @Operation(summary = "Login com email e senha")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request,
                                               @RequestHeader(value = "X-Tenant-Id", required = false) UUID tenantId) {
        UUID tid = resolveTenantId(tenantId);
        return ResponseEntity.ok(authService.login(request, tid));
    }

    @PostMapping("/logout")
    @Operation(summary = "Encerrar sessão (invalidar refresh token)")
    public ResponseEntity<Void> logout(@RequestBody(required = false) RefreshTokenRequest request) {
        if (request != null && request.getRefreshToken() != null) {
            authService.logout(request.getRefreshToken());
        }
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar access token via refresh token")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Solicitar link de recuperação de senha")
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request,
                                              @RequestHeader(value = "X-Tenant-Id", required = false) UUID tenantId) {
        UUID tid = resolveTenantId(tenantId);
        authService.forgotPassword(request, tid);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Redefinir senha com token de recuperação")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/oauth/{provider}")
    @Operation(summary = "Iniciar fluxo OAuth (Google, Microsoft)")
    public ResponseEntity<Void> oauthRedirect(@PathVariable String provider,
                                              @RequestParam("redirect_uri") String redirectUri) {
        String url = authService.getOAuthRedirectUrl(provider, redirectUri);
        return ResponseEntity.status(HttpStatus.FOUND).location(java.net.URI.create(url)).build();
    }

    @GetMapping("/oauth/{provider}/callback")
    @Operation(summary = "Callback OAuth — troca code por token")
    public ResponseEntity<AuthResponse> oauthCallback(@PathVariable String provider,
                                                      @RequestParam("code") String code,
                                                      @RequestParam(value = "state", required = false) String state,
                                                      @RequestHeader(value = "X-Tenant-Id", required = false) UUID tenantId) {
        UUID tid = resolveTenantId(tenantId);
        return ResponseEntity.ok(authService.oauthCallback(provider, code, state, tid));
    }

    private static UUID resolveTenantId(UUID tenantId) {
        if (tenantId != null) return tenantId;
        UUID fromContext = TenantContext.getTenantId();
        if (fromContext != null) return fromContext;
        return UUID.fromString("00000000-0000-0000-0000-000000000001");
    }
}
