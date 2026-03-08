package ai.axonios.identity.service;

import ai.axonios.identity.domain.AppRole;
import ai.axonios.identity.domain.Tenant;
import ai.axonios.identity.domain.User;
import ai.axonios.identity.dto.user.*;
import ai.axonios.identity.exception.ConflictException;
import ai.axonios.identity.exception.ResourceNotFoundException;
import ai.axonios.identity.repository.TenantRepository;
import ai.axonios.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public PagedUsersResponse listUsers(UUID tenantId, int page, int size, String search, AppRole role) {
        Pageable pageable = PageRequest.of(page, size);
        Page<User> result;
        if (search != null && !search.isBlank() && role != null) {
            result = userRepository.findByTenant_IdAndEmailContainingIgnoreCaseAndRole(tenantId, search.trim(), role, pageable);
        } else if (search != null && !search.isBlank()) {
            result = userRepository.findByTenant_IdAndEmailContainingIgnoreCase(tenantId, search.trim(), pageable);
        } else if (role != null) {
            result = userRepository.findByTenant_IdAndRole(tenantId, role, pageable);
        } else {
            result = userRepository.findByTenant_Id(tenantId, pageable);
        }
        return PagedUsersResponse.builder()
                .content(result.getContent().stream().map(this::toUserDetailResponse).toList())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .page(result.getNumber())
                .size(result.getSize())
                .build();
    }

    @Transactional
    public void inviteUser(UUID tenantId, InviteUserRequest request) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", tenantId));
        if (userRepository.existsByTenant_IdAndEmail(tenant.getId(), request.getEmail().trim().toLowerCase())) {
            throw new ConflictException("Email já cadastrado neste tenant");
        }
        String tempPassword = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        User user = User.builder()
                .tenant(tenant)
                .email(request.getEmail().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(tempPassword))
                .displayName(request.getDisplayName() != null ? request.getDisplayName() : request.getEmail())
                .role(request.getRole())
                .build();
        userRepository.save(user);
        log.info("User invited userId={} tenantId={} email={}", user.getId(), tenantId, user.getEmail());
        // TODO: enviar email de convite com link e senha temporária
    }

    @Transactional(readOnly = true)
    public UserDetailResponse getUser(UUID tenantId, UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        if (!user.getTenant().getId().equals(tenantId)) {
            throw new ResourceNotFoundException("User", userId);
        }
        return toUserDetailResponse(user);
    }

    @Transactional
    public void removeUser(UUID tenantId, UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        if (!user.getTenant().getId().equals(tenantId)) {
            throw new ResourceNotFoundException("User", userId);
        }
        userRepository.delete(user);
        log.info("User removed userId={} tenantId={}", userId, tenantId);
    }

    @Transactional
    public void changeUserRole(UUID tenantId, UUID userId, ChangeRoleRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        if (!user.getTenant().getId().equals(tenantId)) {
            throw new ResourceNotFoundException("User", userId);
        }
        user.setRole(request.getRole());
        userRepository.save(user);
        log.info("User role changed userId={} newRole={}", userId, request.getRole());
    }

    private UserDetailResponse toUserDetailResponse(User user) {
        return UserDetailResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .displayName(user.getDisplayName())
                .avatarUrl(user.getAvatarUrl())
                .role(user.getRole())
                .lastLogin(user.getLastLoginAt())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
