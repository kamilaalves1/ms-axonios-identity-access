package ai.axonios.identity.controller;

import ai.axonios.identity.dto.auth.LoginRequest;
import ai.axonios.identity.dto.auth.SignupRequest;
import ai.axonios.identity.dto.profile.UpdateProfileRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProfileControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final UUID TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private String obtainAccessToken() throws Exception {
        SignupRequest signup = new SignupRequest();
        signup.setName("Profile User");
        signup.setEmail("profile@test.com");
        signup.setPassword("password123");
        mockMvc.perform(post("/auth/signup")
                .header("X-Tenant-Id", TENANT_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signup)));

        LoginRequest login = new LoginRequest();
        login.setEmail("profile@test.com");
        login.setPassword("password123");
        ResultActions result = mockMvc.perform(post("/auth/login")
                .header("X-Tenant-Id", TENANT_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(login)));
        String body = result.andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("accessToken").asText();
    }

    @Test
    void getMyProfile_returns200WithProfile() throws Exception {
        String token = obtainAccessToken();

        mockMvc.perform(get("/profile/me")
                        .header("Authorization", "Bearer " + token)
                        .header("X-Tenant-Id", TENANT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("profile@test.com"))
                .andExpect(jsonPath("$.displayName").value("Profile User"));
    }

    @Test
    void updateMyProfile_returns200WithUpdatedProfile() throws Exception {
        String token = obtainAccessToken();
        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setDisplayName("Updated Name");
        request.setPhone("+5511999999999");

        mockMvc.perform(put("/profile/me")
                        .header("Authorization", "Bearer " + token)
                        .header("X-Tenant-Id", TENANT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("Updated Name"))
                .andExpect(jsonPath("$.phone").value("+5511999999999"));
    }

    @Test
    void getMyProfile_returns401WithoutToken() throws Exception {
        mockMvc.perform(get("/profile/me")
                        .header("X-Tenant-Id", TENANT_ID))
                .andExpect(status().isUnauthorized());
    }
}
