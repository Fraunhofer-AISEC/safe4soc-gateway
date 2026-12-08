package de.fraunhofer.aisec.s4sgateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.security.cert.X509Certificate;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "gateway.security.require-certificate-roles=false")
@AutoConfigureMockMvc
@ActiveProfiles("sender")
class CertificateRolesDisabledTests {
    @Autowired MockMvc mvc;

    @Test
    void unmappedCertificateSatisfiesRoleChecksButCsrfStillApplies() throws Exception {
        X509Certificate certificate = mock(X509Certificate.class);
        when(certificate.getEncoded()).thenReturn(new byte[]{1});
        RequestPostProcessor client = request -> {
            request.setSecure(true);
            request.setAttribute("jakarta.servlet.request.X509Certificate", new X509Certificate[]{certificate});
            return request;
        };

        mvc.perform(get("/status")).andExpect(status().isUnauthorized());
        mvc.perform(get("/status").with(client)).andExpect(status().isOk());
        mvc.perform(get("/actuator/metrics").with(client)).andExpect(status().isOk());
        mvc.perform(post("/reloadconfig").with(client)).andExpect(status().isForbidden());
    }
}
