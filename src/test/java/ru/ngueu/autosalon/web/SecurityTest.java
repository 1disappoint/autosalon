package ru.ngueu.autosalon.web;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** Тесты разграничения прав доступа к REST API. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
@Transactional
class SecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void anonymousRequestIsRejected() throws Exception {
        mockMvc.perform(get("/api/cars")).andExpect(status().isUnauthorized());
    }

    @Test
    void viewerCanReadCars() throws Exception {
        mockMvc.perform(get("/api/cars").with(httpBasic("viewer", "viewer123")))
                .andExpect(status().isOk());
    }

    @Test
    void viewerCannotCreateSale() throws Exception {
        String body = """
                {"carId": 1, "clientId": 1, "employeeId": 1, "price": 100000, "paymentType": "CASH"}
                """;
        mockMvc.perform(post("/api/sales")
                        .with(httpBasic("viewer", "viewer123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    void managerCanCreateSale() throws Exception {
        String body = """
                {"carId": 1, "clientId": 1, "employeeId": 1, "price": 100000, "paymentType": "CASH"}
                """;
        mockMvc.perform(post("/api/sales")
                        .with(httpBasic("manager", "manager123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());
    }
}
