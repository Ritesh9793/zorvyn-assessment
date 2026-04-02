package com.zorvyn.assignment.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AssignmentApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void dashboardSummaryShouldBeAccessibleToViewer() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary")
                        .with(SecurityMockMvcRequestPostProcessors.httpBasic("viewer", "viewer123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalIncome").exists())
                .andExpect(jsonPath("$.totalExpenses").exists());
    }

    @Test
    void analystShouldNotCreateFinanceRecord() throws Exception {
        String payload = """
                {
                  "amount": 500.00,
                  "type": "EXPENSE",
                  "category": "Travel",
                  "recordDate": "2026-04-01",
                  "notes": "Team commute"
                }
                """;

        mockMvc.perform(post("/api/records")
                        .with(SecurityMockMvcRequestPostProcessors.httpBasic("analyst", "analyst123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminShouldCreateFinanceRecord() throws Exception {
        String payload = """
                {
                  "amount": 1500.00,
                  "type": "INCOME",
                  "category": "Bonus",
                  "recordDate": "2026-04-01",
                  "notes": "Quarterly performance bonus"
                }
                """;

        mockMvc.perform(post("/api/records")
                        .with(SecurityMockMvcRequestPostProcessors.httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.category").value("Bonus"))
                .andExpect(jsonPath("$.createdBy").value("admin"));
    }

    @Test
    void invalidFinanceRecordPayloadShouldReturnBadRequest() throws Exception {
        String payload = """
                {
                  "amount": 0,
                  "type": "INCOME",
                  "category": "",
                  "recordDate": "2026-04-01"
                }
                """;

        mockMvc.perform(post("/api/records")
                        .with(SecurityMockMvcRequestPostProcessors.httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void viewerShouldNotAccessUserManagement() throws Exception {
        mockMvc.perform(get("/api/users")
                        .with(SecurityMockMvcRequestPostProcessors.httpBasic("viewer", "viewer123")))
                .andExpect(status().isForbidden());
    }

    @Test
    void recordsEndpointShouldSupportPagination() throws Exception {
        mockMvc.perform(get("/api/records")
                        .param("page", "0")
                        .param("size", "2")
                        .with(SecurityMockMvcRequestPostProcessors.httpBasic("analyst", "analyst123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").exists());
    }

    @Test
    void loginShouldReturnBearerToken() throws Exception {
        String payload = """
                {
                  "username": "admin",
                  "password": "admin123"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isString())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.username").value("admin"));
    }

    @Test
    void bearerTokenShouldAccessDashboardSummary() throws Exception {
        String loginPayload = """
                {
                  "username": "viewer",
                  "password": "viewer123"
                }
                """;

        String tokenResponse = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginPayload))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String accessToken = tokenResponse.split("\"accessToken\":\"")[1].split("\"")[0];

        mockMvc.perform(get("/api/dashboard/summary")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.netBalance").exists());
    }

    @Test
    void updatingUserShouldRefreshUpdatedAtTimestamp() throws Exception {
        String payload = """
                {
                  "fullName": "System Admin Updated",
                  "role": "ADMIN",
                  "status": "ACTIVE",
                  "password": "admin123"
                }
                """;

        mockMvc.perform(put("/api/users/1")
                        .with(SecurityMockMvcRequestPostProcessors.httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.updatedAt").exists());
    }
}
