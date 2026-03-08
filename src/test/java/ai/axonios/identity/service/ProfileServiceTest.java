package ai.axonios.identity.service;

import ai.axonios.identity.domain.AppRole;
import ai.axonios.identity.domain.Tenant;
import ai.axonios.identity.domain.User;
import ai.axonios.identity.dto.profile.*;
import ai.axonios.identity.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private ProfileService profileService;

    private User user;
    private static final UUID USER_ID = UUID.randomUUID();
    private static final UUID TENANT_ID = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        Tenant tenant = new Tenant();
        tenant.setId(TENANT_ID);
        tenant.setName("Tenant");
        tenant.setSlug("tenant");
        tenant.setCreatedAt(Instant.now());

        user = new User();
        user.setId(USER_ID);
        user.setTenant(tenant);
        user.setEmail("user@test.com");
        user.setPasswordHash("hashed");
        user.setDisplayName("User");
        user.setPhone(null);
        user.setAvatarUrl(null);
        user.setRole(AppRole.user);
        user.setCreatedAt(Instant.now());
        user.setUpdatedAt(Instant.now());
    }

    @Test
    void getMyProfile_returnsProfileResponse() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));

        ProfileResponse response = profileService.getMyProfile(USER_ID);

        assertThat(response.getUserId()).isEqualTo(USER_ID);
        assertThat(response.getEmail()).isEqualTo("user@test.com");
        assertThat(response.getDisplayName()).isEqualTo("User");
        assertThat(response.getTenantId()).isEqualTo(TENANT_ID);
        assertThat(response.getRole()).isEqualTo(AppRole.user);
    }

    @Test
    void updateMyProfile_updatesAndReturnsProfile() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setDisplayName("New Name");
        request.setPhone("+5511999999999");

        ProfileResponse response = profileService.updateMyProfile(USER_ID, request);

        assertThat(response.getDisplayName()).isEqualTo("New Name");
        assertThat(response.getPhone()).isEqualTo("+5511999999999");
        verify(userRepository).save(user);
    }

    @Test
    void changePassword_updatesPasswordWhenCurrentCorrect() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("current", "hashed")).thenReturn(true);
        when(passwordEncoder.encode("newPassword")).thenReturn("newHashed");
        when(userRepository.save(any(User.class))).thenReturn(user);

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("current");
        request.setNewPassword("newPassword");

        profileService.changePassword(USER_ID, request);

        verify(passwordEncoder).encode("newPassword");
        verify(userRepository).save(user);
        assertThat(user.getPasswordHash()).isEqualTo("newHashed");
    }

    @Test
    void changePassword_throwsWhenCurrentIncorrect() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("wrong");
        request.setNewPassword("newPassword");

        assertThatThrownBy(() -> profileService.changePassword(USER_ID, request))
                .isInstanceOf(ai.axonios.identity.exception.UnauthorizedException.class)
                .hasMessageContaining("Senha atual incorreta");
        verify(userRepository, never()).save(any());
    }
}
