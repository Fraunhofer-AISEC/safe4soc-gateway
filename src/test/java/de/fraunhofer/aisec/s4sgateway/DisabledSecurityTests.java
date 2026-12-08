package de.fraunhofer.aisec.s4sgateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"gateway.security.enabled=false", "endpoints.setisa.enabled=false"})
@AutoConfigureMockMvc
@ActiveProfiles("sender")
class DisabledSecurityTests {
    @Autowired MockMvc mvc;

    @Test
    void requestsReachGatewayWithoutAuthenticationOrCsrf() throws Exception {
        mvc.perform(get("/status")).andExpect(status().isOk());
        mvc.perform(post("/setisa").content("{}")).andExpect(status().isNotAcceptable());
        mvc.perform(get("/csrf")).andExpect(status().isNotFound());
        mvc.perform(get("/actuator/metrics")).andExpect(status().isOk());
    }
}
