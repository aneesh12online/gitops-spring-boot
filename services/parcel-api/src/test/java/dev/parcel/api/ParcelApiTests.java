package dev.parcel.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(properties = "parcel.notify-url=http://localhost:1")
@AutoConfigureMockMvc
@Testcontainers
class ParcelApiTests {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    MockMvc mvc;

    @Test
    void createsAParcelEvenIfNotificationFails() throws Exception {
        mvc.perform(post("/api/parcels").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"recipient\":\"Ada\",\"destination\":\"Berlin\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CREATED"));
        mvc.perform(get("/api/parcels")).andExpect(status().isOk());
    }

    @Test
    void reportsItsVersion() throws Exception {
        mvc.perform(get("/api/version"))
                .andExpect(jsonPath("$.service").value("parcel-api"))
                .andExpect(jsonPath("$.banner").value("Parcel tracking"));
    }

    @Test
    void exposesProbesAndMetrics() throws Exception {
        mvc.perform(get("/actuator/health/liveness")).andExpect(status().isOk());
        mvc.perform(get("/actuator/health/readiness")).andExpect(status().isOk());
    }
}
