package ai.axonios.identity.controller;

import ai.axonios.identity.dto.profile.*;
import ai.axonios.identity.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/profile/me")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Profile", description = "BC: Identity & Access — Perfil do usuário autenticado")
@SecurityRequirement(name = "BearerAuth")
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping
    @Operation(summary = "Obter perfil do usuário autenticado")
    public ResponseEntity<ProfileResponse> getMyProfile(Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(profileService.getMyProfile(userId));
    }

    @PutMapping
    @Operation(summary = "Atualizar perfil do usuário autenticado")
    public ResponseEntity<ProfileResponse> updateMyProfile(Authentication authentication,
                                                          @Valid @RequestBody UpdateProfileRequest request) {
        UUID userId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(profileService.updateMyProfile(userId, request));
    }

    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload de avatar do usuário")
    public ResponseEntity<AvatarResponse> uploadAvatar(Authentication authentication,
                                                      @RequestParam("file") MultipartFile file) {
        UUID userId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(profileService.uploadAvatar(userId, file));
    }

    @PostMapping("/change-password")
    @Operation(summary = "Alterar senha (usuário autenticado)")
    public ResponseEntity<Void> changePassword(Authentication authentication,
                                             @Valid @RequestBody ChangePasswordRequest request) {
        UUID userId = (UUID) authentication.getPrincipal();
        profileService.changePassword(userId, request);
        return ResponseEntity.ok().build();
    }
}
