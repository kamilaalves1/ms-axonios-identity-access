package ai.axonios.identity.service;

import ai.axonios.identity.domain.*;
import ai.axonios.identity.dto.auth.*;
import ai.axonios.identity.exception.ConflictException;
import ai.axonios.identity.exception.UnauthorizedException;
import ai.axonios.identity.repository.*;
import ai.axonios.identity.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int RESET_TOKEN_BYTES = 32;

    @Transactional
    public AuthResponse signup(SignupRequest request, UUID tenantId) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseGet(() -> createDefaultTenant(tenantId));

        if (userRepository.existsByTenant_IdAndEmail(tenant.getId(), request.getEmail())) {
            log.warn("Signup failed: email already exists in tenant tenantId={} email={}", tenantId, request.getEmail());
            throw new ConflictException("Email já cadastrado");
        }

        User user = User.builder()
                .tenant(tenant)
                .email(request.getEmail().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .displayName(request.getName())
                .role(AppRole.user)
                .build();
        user = userRepository.save(user);
        log.info("User signed up userId={} tenantId={} email={}", user.getId(), tenant.getId(), user.getEmail());

        return buildAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request, UUID tenantId) {
        User user = userRepository.findByTenant_IdAndEmail(tenantId, request.getEmail().trim().toLowerCase())
                .orElseThrow(() -> new UnauthorizedException("Credenciais inválidas"));

        if (user.getPasswordHash() == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            log.warn("Login failed: invalid password userId={}", user.getId());
            throw new UnauthorizedException("Credenciais inválidas");
        }

        user.setLastLoginAt(Instant.now());
        userRepository.save(user);
        log.info("User logged in userId={} tenantId={}", user.getId(), tenantId);
        return buildAuthResponse(user);
    }

    @Transactional
    public void logout(String refreshTokenValue) {
        refreshTokenRepository.findByTokenValue(refreshTokenValue)
                .ifPresent(rt -> {
                    refreshTokenRepository.delete(rt);
                    log.info("User logged out userId={}", rt.getUser().getId());
                });
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        String tokenValue = request.getRefreshToken();
        RefreshToken rt = refreshTokenRepository.findByTokenValue(tokenValue)
                .orElseThrow(() -> new UnauthorizedException("Refresh token inválido ou expirado"));

        if (rt.getExpiresAt().isBefore(Instant.now())) {
            refreshTokenRepository.delete(rt);
            throw new UnauthorizedException("Refresh token expirado");
        }

        User user = rt.getUser();
        refreshTokenRepository.delete(rt);
        log.info("Token refreshed userId={}", user.getId());
        return buildAuthResponse(user);
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request, UUID tenantId) {
        userRepository.findByTenant_IdAndEmail(tenantId, request.getEmail().trim().toLowerCase())
                .ifPresent(user -> {
                    String tokenValue = generateResetToken();
                    PasswordResetToken prt = PasswordResetToken.builder()
                            .user(user)
                            .tokenValue(tokenValue)
                            .expiresAt(Instant.now().plusSeconds(3600))
                            .build();
                    passwordResetTokenRepository.save(prt);
                    log.info("Password reset token created userId={}; in production send email with token", user.getId());
                    // TODO: enviar email com link contendo token
                });
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken prt = passwordResetTokenRepository.findByTokenValue(request.getToken())
                .orElseThrow(() -> new IllegalArgumentException("Token de recuperação inválido ou expirado"));

        if (prt.getExpiresAt().isBefore(Instant.now())) {
            passwordResetTokenRepository.delete(prt);
            throw new IllegalArgumentException("Token de recuperação expirado");
        }

        User user = prt.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        passwordResetTokenRepository.delete(prt);
        log.info("Password reset completed userId={}", user.getId());
    }

    public String getOAuthRedirectUrl(String provider, String redirectUri) {
        if (!"google".equals(provider) && !"microsoft".equals(provider)) {
            throw new IllegalArgumentException("Provider OAuth não suportado: " + provider);
        }
        // Stub: em produção usar ClientRegistrationRepository e OAuth2AuthorizationRequestRedirectFilter
        String base = "google".equals(provider)
                ? "https://accounts.google.com/o/oauth2/v2/auth"
                : "https://login.microsoftonline.com/common/oauth2/v2.0/authorize";
        return base + "?client_id=stub&redirect_uri=" + redirectUri + "&response_type=code&scope=openid%20email%20profile";
    }

    @Transactional
    public AuthResponse oauthCallback(String provider, String code, String state, UUID tenantId) {
        if (!"google".equals(provider) && !"microsoft".equals(provider)) {
            throw new IllegalArgumentException("Provider OAuth não suportado: " + provider);
        }
        // Stub: em produção trocar code por token e obter perfil do provedor
        log.info("OAuth callback provider={} code={} state={} tenantId={}", provider, code != null ? "present" : "null", state, tenantId);
        throw new UnauthorizedException("OAuth não configurado neste ambiente. Configure client ID/secret para " + provider);
    }

    private AuthResponse buildAuthResponse(User user) {
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);
        refreshTokenRepository.save(RefreshToken.builder()
                .user(user)
                .tokenValue(refreshToken)
                .expiresAt(Instant.now().plusSeconds(jwtService.getRefreshTokenValiditySeconds()))
                .build());

        AuthUserInfo userInfo = AuthUserInfo.builder()
                .id(user.getId())
                .email(user.getEmail())
                .displayName(user.getDisplayName())
                .avatarUrl(user.getAvatarUrl())
                .tenantId(user.getTenant().getId())
                .role(user.getRole())
                .build();

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtService.getAccessTokenValiditySeconds())
                .user(userInfo)
                .build();
    }

    private Tenant createDefaultTenant(UUID tenantId) {
        Tenant t = Tenant.builder()
                .id(tenantId != null ? tenantId : UUID.randomUUID())
                .name("Tenant " + tenantId)
                .slug(tenantId.toString().replace("-", "").substring(0, 16))
                .plan("starter")
                .status("active")
                .build();
        return tenantRepository.save(t);
    }

    private static String generateResetToken() {
        byte[] bytes = new byte[RESET_TOKEN_BYTES];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
