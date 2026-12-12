package com.example.paypulse.api;

import com.example.paypulse.model.UserRole;
import com.example.paypulse.model.UserStatus;
import com.example.paypulse.support.ApiIntegrationTest;
import com.example.paypulse.support.UserFixtures;
import com.example.paypulse.support.UserFixtures.TestUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserSelfActionApiTest extends ApiIntegrationTest {

    private TestUser admin;

    @BeforeEach
    void setUp() {
        long organisationId = fixtures.organisation();
        admin = fixtures.user(organisationId, UserRole.ADMIN, UserStatus.ACTIVE);
        fixtures.user(organisationId, UserRole.ADMIN, UserStatus.ACTIVE);
    }

    @Test
    void anAdminCannotDeleteTheirOwnAccount() throws Exception {
        expectSelfActionNotAllowed(performAs(admin, delete("/api/users/{id}", admin.id())));

        assertThat(fixtures.row(admin.id())).containsEntry("deleted_at", null).containsEntry("is_active", true);
    }

    @Test
    void anAdminCannotDeactivateTheirOwnAccountThroughTheDeactivateRoute() throws Exception {
        expectSelfActionNotAllowed(performAs(admin, post("/api/users/{id}/deactivate", admin.id())));

        assertThat(fixtures.row(admin.id())).containsEntry("status", "ACTIVE").containsEntry("is_active", true);
    }

    @Test
    void anAdminCannotDeactivateTheirOwnAccountThroughAnUpdate() throws Exception {
        expectSelfActionNotAllowed(update(Map.of("status", "INACTIVE")));

        assertThat(fixtures.row(admin.id())).containsEntry("status", "ACTIVE").containsEntry("is_active", true);
    }

    @Test
    void anAdminCannotChangeTheirOwnRole() throws Exception {
        expectSelfActionNotAllowed(update(Map.of("role", "USER")));

        assertThat(fixtures.row(admin.id())).containsEntry("role", "ADMIN");
    }

    @Test
    void anAdminCanEditTheirOwnNameEmailAndPhone() throws Exception {
        String email = UserFixtures.uniqueEmail();
        Map<String, Object> body = Map.of("firstName", "Renamed", "lastName", "Changed", "email", email,
                "phone", "+385915550101", "role", "ADMIN", "status", "ACTIVE");

        update(body)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Renamed"))
                .andExpect(jsonPath("$.lastName").value("Changed"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.phone").value("+385915550101"))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    private ResultActions update(Map<String, Object> body) throws Exception {
        return performAs(admin, withJson(patch("/api/users/{id}", admin.id()), body));
    }

    private static void expectSelfActionNotAllowed(ResultActions result) throws Exception {
        result.andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("SELF_ACTION_NOT_ALLOWED"));
    }
}
