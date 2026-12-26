
package com.nexora.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class NotificationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // 1. Create notification successfully
    @Test
    void shouldCreateNotificationThroughApi() throws Exception {

        String request = """
                {
                    "recipient": "integration@example.com",
                    "message": "Welcome to Nexora"
                }
                """;

        mockMvc.perform(post("/api/v1/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.recipient")
                        .value("integration@example.com"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    // 2. Reject invalid email
    @Test
    void shouldRejectInvalidEmailAddress() throws Exception {

        String request = """
                {
                    "recipient": "invalid-email",
                    "message": "Testing validation"
                }
                """;

        mockMvc.perform(post("/api/v1/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.messages").isArray())
                .andExpect(jsonPath("$.messages").isNotEmpty());
    }

    // 3. Reject blank message
    @Test
    void shouldRejectBlankMessage() throws Exception {

        String request = """
                {
                    "recipient": "valid@example.com",
                    "message": "   "
                }
                """;

        mockMvc.perform(post("/api/v1/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.messages").isNotEmpty());
    }

    // 4. Fetch notification by ID
    @Test
    void shouldGetNotificationById() throws Exception {

        long id = createNotification();

        mockMvc.perform(get("/api/v1/notifications/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.recipient")
                        .value("integration@example.com"));
    }

    // 5. Return 404 for missing notification
    @Test
    void shouldReturn404ForMissingNotification() throws Exception {

        mockMvc.perform(get("/api/v1/notifications/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // 6. Fetch paginated notifications
    @Test
    void shouldReturnPaginatedNotifications() throws Exception {

        createNotification();

        mockMvc.perform(get("/api/v1/notifications")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.number").value(0));
    }

    // 7. Allow valid status transitions
    @Test
    void shouldAllowValidStatusTransitions() throws Exception {

        long id = createNotification();

        updateStatus(id, "PROCESSING")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PROCESSING"));

        updateStatus(id, "SENT")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SENT"));
    }

    // 8. Reject invalid status transitions
    @Test
    void shouldRejectInvalidStatusTransition() throws Exception {

        long id = createNotification();

        updateStatus(id, "PROCESSING")
                .andExpect(status().isOk());

        updateStatus(id, "PENDING")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.messages[0]")
                        .value("Invalid status transition: PROCESSING -> PENDING"));
    }

    // 9. Archive notification
    @Test
    void shouldArchiveNotification() throws Exception {

        long id = createNotification();

        mockMvc.perform(delete("/api/v1/notifications/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
    }

    // 10. Archived notifications must not appear in active list
    @Test
    void shouldExcludeArchivedNotificationsFromActiveList()
            throws Exception {

        long id = createNotification();

        mockMvc.perform(delete("/api/v1/notifications/" + id))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/notifications")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(
                        "$.content[?(@.recipient == 'integration@example.com')]"
                ).isEmpty());
    }

    // Helper: Create a notification and return its generated ID
    private long createNotification() throws Exception {

        String request = """
                {
                    "recipient": "integration@example.com",
                    "message": "Integration test notification"
                }
                """;

        MvcResult result = mockMvc.perform(
                        post("/api/v1/notifications")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request))
                .andExpect(status().isAccepted())
                .andReturn();

        Number id = JsonPath.read(
                result.getResponse().getContentAsString(),
                "$.id"
        );

        return id.longValue();
    }

    // Helper: Update notification status
    private org.springframework.test.web.servlet.ResultActions updateStatus(
            long id, String newStatus) throws Exception {

        String request = """
                {
                    "status": "%s"
                }
                """.formatted(newStatus);

        return mockMvc.perform(
                patch("/api/v1/notifications/" + id + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request)
        );
    }
}
