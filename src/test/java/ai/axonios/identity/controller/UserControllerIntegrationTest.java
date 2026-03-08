package ai.axonios.identity.controller;

import ai.axonios.identity.dto.auth.LoginRequest;
import ai.axonios.identity.dto.auth.SignupRequest;
import ai.axonios.identity.dto.user.InviteUserRequest;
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
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final UUID TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private String obtainAdminToken() throws Exception {
        SignupRequest signup = new SignupRequest();
        signup.setName("Admin User");
        signup.setEmail("admin@test.com");
        signup.setPassword("password123");
        mockMvc.perform(post("/auth/signup")
                .header("X-Tenant-Id", TENANT_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signup)));
        // Em um cenário real o primeiro usuário seria admin ou alteraríamos role via seed
        LoginRequest login = new LoginRequest();
        login.setEmail("admin@test.com");
        login.setPassword("password123");
        ResultActions result = mockMvc.perform(post("/auth/login")
                .header("X-Tenant-Id", TENANT_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(login)));
        String body = result.andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("accessToken").asText();
    }

    @Test
    void listUsers_returns200WithPage() throws Exception {
        String token = obtainAdminToken();

        mockMvc.perform(get("/users")
                        .header("Authorization", "Bearer " + token)
                        .header("X-Tenant-Id", TENANT_ID)
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").isNumber())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20));
    }

    @Test
    void inviteUser_returns201() throws Exception {
        String token = obtainAdminToken();
        InviteUserRequest request = new InviteUserRequest();
        request.setEmail("invited@test.com");
        request.setRole(ai.axonios.identity.domain.AppRole.user);
        request.setDisplayName("Invited User");

        mockMvc.perform(post("/users")
                        .header("Authorization", "Bearer " + token)
                        .header("X-Tenant-Id", TENANT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }
}
