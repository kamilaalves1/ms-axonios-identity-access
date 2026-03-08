package ai.axonios.identity.service;

import ai.axonios.identity.domain.AppRole;
import ai.axonios.identity.domain.Tenant;
import ai.axonios.identity.domain.User;
import ai.axonios.identity.dto.user.*;
import ai.axonios.identity.exception.ConflictException;
import ai.axonios.identity.exception.ResourceNotFoundException;
import ai.axonios.identity.repository.TenantRepository;
import ai.axonios.identity.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private TenantRepository tenantRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private Tenant tenant;
    private User user;
    private static final UUID TENANT_ID = UUID.randomUUID();
    private static final UUID USER_ID = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        tenant = new Tenant();
        tenant.setId(TENANT_ID);
        tenant.setName("Tenant");
        tenant.setSlug("tenant");
        tenant.setCreatedAt(Instant.now());

        user = new User();
        user.setId(USER_ID);
        user.setTenant(tenant);
        user.setEmail("user@test.com");
        user.setDisplayName("User");
        user.setRole(AppRole.user);
        user.setCreatedAt(Instant.now());
        user.setUpdatedAt(Instant.now());
    }

    @Test
    void listUsers_returnsPagedResponse() {
        when(userRepository.findByTenant_Id(eq(TENANT_ID), any()))
                .thenReturn(new PageImpl<>(List.of(user), PageRequest.of(0, 20), 1));

        PagedUsersResponse response = userService.listUsers(TENANT_ID, 0, 20, null, null);

        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getContent().get(0).getEmail()).isEqualTo("user@test.com");
        assertThat(response.getTotalElements()).isEqualTo(1);
    }

    @Test
    void inviteUser_createsUser() {
        InviteUserRequest request = new InviteUserRequest();
        request.setEmail("new@test.com");
        request.setRole(AppRole.moderator);
        request.setDisplayName("New User");

        when(tenantRepository.findById(TENANT_ID)).thenReturn(Optional.of(tenant));
        when(userRepository.existsByTenant_IdAndEmail(TENANT_ID, "new@test.com")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        userService.inviteUser(TENANT_ID, request);

        verify(userRepository).save(any(User.class));
    }

    @Test
    void inviteUser_throwsConflictWhenEmailExists() {
        InviteUserRequest request = new InviteUserRequest();
        request.setEmail("user@test.com");
        request.setRole(AppRole.user);

        when(tenantRepository.findById(TENANT_ID)).thenReturn(Optional.of(tenant));
        when(userRepository.existsByTenant_IdAndEmail(TENANT_ID, "user@test.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.inviteUser(TENANT_ID, request))
                .isInstanceOf(ConflictException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void getUser_returnsUserDetailWhenSameTenant() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));

        UserDetailResponse response = userService.getUser(TENANT_ID, USER_ID);

        assertThat(response.getId()).isEqualTo(USER_ID);
        assertThat(response.getEmail()).isEqualTo("user@test.com");
    }

    @Test
    void getUser_throwsWhenDifferentTenant() {
        Tenant otherTenant = new Tenant();
        otherTenant.setId(UUID.randomUUID());
        user.setTenant(otherTenant);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> userService.getUser(TENANT_ID, USER_ID))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void changeUserRole_updatesRole() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        ChangeRoleRequest request = new ChangeRoleRequest();
        request.setRole(AppRole.admin);

        userService.changeUserRole(TENANT_ID, USER_ID, request);

        assertThat(user.getRole()).isEqualTo(AppRole.admin);
        verify(userRepository).save(user);
    }
}
