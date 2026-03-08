package ai.axonios.identity.service;

import ai.axonios.identity.domain.User;
import ai.axonios.identity.dto.profile.*;
import ai.axonios.identity.exception.UnauthorizedException;
import ai.axonios.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProfileService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.upload-dir:${java.io.tmpdir}/axonios-uploads}")
    private String uploadDir;

    @Transactional(readOnly = true)
    public ProfileResponse getMyProfile(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("Usuário não encontrado"));
        return toProfileResponse(user);
    }

    @Transactional
    public ProfileResponse updateMyProfile(UUID userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("Usuário não encontrado"));
        if (request.getDisplayName() != null) {
            user.setDisplayName(request.getDisplayName());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        user = userRepository.save(user);
        log.info("Profile updated userId={}", userId);
        return toProfileResponse(user);
    }

    @Transactional
    public AvatarResponse uploadAvatar(UUID userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Arquivo não enviado");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("Usuário não encontrado"));

        String contentType = file.getContentType();
        if (contentType == null || (!contentType.startsWith("image/"))) {
            throw new IllegalArgumentException("Apenas imagens são permitidas para avatar");
        }

        try {
            Path dir = Path.of(uploadDir, "avatars");
            Files.createDirectories(dir);
            String ext = contentType.replace("image/", "");
            if (ext.length() > 4) ext = "jpg";
            String filename = userId + "_" + System.currentTimeMillis() + "." + ext;
            Path target = dir.resolve(filename);
            file.transferTo(target.toFile());
            String avatarUrl = "/api/v1/uploads/avatars/" + filename;
            user.setAvatarUrl(avatarUrl);
            userRepository.save(user);
            log.info("Avatar uploaded userId={} file={}", userId, filename);
            return AvatarResponse.builder().avatarUrl(avatarUrl).build();
        } catch (IOException e) {
            log.error("Failed to save avatar", e);
            throw new RuntimeException("Falha ao salvar avatar");
        }
    }

    @Transactional
    public void changePassword(UUID userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("Usuário não encontrado"));
        if (user.getPasswordHash() == null || !passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Senha atual incorreta");
        }
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        log.info("Password changed userId={}", userId);
    }

    private static ProfileResponse toProfileResponse(User user) {
        return ProfileResponse.builder()
                .id(user.getId())
                .userId(user.getId())
                .displayName(user.getDisplayName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .avatarUrl(user.getAvatarUrl())
                .tenantId(user.getTenant().getId())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
