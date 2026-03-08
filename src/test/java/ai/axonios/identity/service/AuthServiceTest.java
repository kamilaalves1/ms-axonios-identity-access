package ai.axonios.identity.service;

import ai.axonios.identity.domain.AppRole;
import ai.axonios.identity.domain.Tenant;
import ai.axonios.identity.domain.User;
import ai.axonios.identity.dto.auth.*;
import ai.axonios.identity.exception.ConflictException;
import ai.axonios.identity.exception.UnauthorizedException;
import ai.axonios.identity.repository.*;
import ai.axonios.identity.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private TenantRepository tenantRepository;
    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @Mock
    private PasswordResetTokenRepository passwordResetTokenRepository;
    @Mock
    private JwtService jwtService;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    private Tenant tenant;
    private User user;
    private static final UUID TENANT_ID = UUID.randomUUID();
    private static final UUID USER_ID = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        tenant = new Tenant();
        tenant.setId(TENANT_ID);
        tenant.setName("Test Tenant");
        tenant.setSlug("test-tenant");
        tenant.setPlan("starter");
        tenant.setStatus("active");
        tenant.setCreatedAt(Instant.now());

        user = new User();
        user.setId(USER_ID);
        user.setTenant(tenant);
        user.setEmail("user@test.com");
        user.setPasswordHash("$2a$10$hashed");
        user.setDisplayName("User");
        user.setRole(AppRole.user);
        user.setCreatedAt(Instant.now());
        user.setUpdatedAt(Instant.now());
    }

    @Test
    void signup_createsUserAndReturnsAuthResponse() {
        SignupRequest request = new SignupRequest();
        request.setName("New User");
        request.setEmail("new@test.com");
        request.setPassword("password123");

        when(tenantRepository.findById(TENANT_ID)).thenReturn(Optional.of(tenant));
        when(userRepository.existsByTenant_IdAndEmail(TENANT_ID, "new@test.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(UUID.randomUUID());
            return u;
        });
        when(jwtService.generateAccessToken(any())).thenReturn("accessToken");
        when(jwtService.generateRefreshToken(any())).thenReturn("refreshToken");
        when(jwtService.getRefreshTokenValiditySeconds()).thenReturn(604800L);
        when(jwtService.getAccessTokenValiditySeconds()).thenReturn(900L);

        AuthResponse response = authService.signup(request, TENANT_ID);

        assertThat(response.getAccessToken()).isEqualTo("accessToken");
        assertThat(response.getRefreshToken()).isEqualTo("refreshToken");
        assertThat(response.getUser().getEmail()).isEqualTo("new@test.com");
        assertThat(response.getUser().getDisplayName()).isEqualTo("New User");
        verify(userRepository).save(any(User.class));
        verify(refreshTokenRepository).save(any());
    }

    @Test
    void signup_throwsConflictWhenEmailExists() {
        SignupRequest request = new SignupRequest();
        request.setName("New User");
        request.setEmail("user@test.com");
        request.setPassword("password123");

        when(tenantRepository.findById(TENANT_ID)).thenReturn(Optional.of(tenant));
        when(userRepository.existsByTenant_IdAndEmail(TENANT_ID, "user@test.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.signup(request, TENANT_ID))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("já cadastrado");
        verify(userRepository, never()).save(any());
    }

    @Test
    void login_returnsAuthResponseWhenCredentialsValid() {
        LoginRequest request = new LoginRequest();
        request.setEmail("user@test.com");
        request.setPassword("password123");

        when(userRepository.findByTenant_IdAndEmail(TENANT_ID, "user@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", user.getPasswordHash())).thenReturn(true);
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(jwtService.generateAccessToken(any())).thenReturn("access");
        when(jwtService.generateRefreshToken(any())).thenReturn("refresh");
        when(jwtService.getRefreshTokenValiditySeconds()).thenReturn(604800L);
        when(jwtService.getAccessTokenValiditySeconds()).thenReturn(900L);

        AuthResponse response = authService.login(request, TENANT_ID);

        assertThat(response.getAccessToken()).isEqualTo("access");
        assertThat(response.getUser().getEmail()).isEqualTo("user@test.com");
    }

    @Test
    void login_throwsUnauthorizedWhenWrongPassword() {
        LoginRequest request = new LoginRequest();
        request.setEmail("user@test.com");
        request.setPassword("wrong");

        when(userRepository.findByTenant_IdAndEmail(TENANT_ID, "user@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", user.getPasswordHash())).thenReturn(false);

        assertThatThrownBy(() -> authService.login(request, TENANT_ID))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("Credenciais inválidas");
    }

    @Test
    void login_throwsUnauthorizedWhenUserNotFound() {
        LoginRequest request = new LoginRequest();
        request.setEmail("unknown@test.com");
        request.setPassword("password");

        when(userRepository.findByTenant_IdAndEmail(TENANT_ID, "unknown@test.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(request, TENANT_ID))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void logout_deletesRefreshToken() {
        var rt = ai.axonios.identity.domain.RefreshToken.builder()
                .user(user)
                .tokenValue("refreshValue")
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();
        when(refreshTokenRepository.findByTokenValue("refreshValue")).thenReturn(Optional.of(rt));

        authService.logout("refreshValue");

        verify(refreshTokenRepository).delete(rt);
    }

    @Test
    void refresh_returnsNewAuthResponse() {
        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken("validRefresh");
        var rt = ai.axonios.identity.domain.RefreshToken.builder()
                .user(user)
                .tokenValue("validRefresh")
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();
        when(refreshTokenRepository.findByTokenValue("validRefresh")).thenReturn(Optional.of(rt));
        when(jwtService.generateAccessToken(any())).thenReturn("newAccess");
        when(jwtService.generateRefreshToken(any())).thenReturn("newRefresh");
        when(jwtService.getRefreshTokenValiditySeconds()).thenReturn(604800L);
        when(jwtService.getAccessTokenValiditySeconds()).thenReturn(900L);

        AuthResponse response = authService.refresh(request);

        assertThat(response.getAccessToken()).isEqualTo("newAccess");
        verify(refreshTokenRepository).delete(rt);
        verify(refreshTokenRepository).save(any());
    }
}
