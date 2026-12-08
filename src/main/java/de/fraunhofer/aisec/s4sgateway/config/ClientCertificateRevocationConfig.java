package de.fraunhofer.aisec.s4sgateway.config;

import org.apache.tomcat.util.net.SSLHostConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.Ssl;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.Assert;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStoreException;
import java.security.cert.X509Certificate;
import java.util.Collections;

@Configuration(proxyBeanMethods = false)
public class ClientCertificateRevocationConfig {
    @Bean
    WebServerFactoryCustomizer<TomcatServletWebServerFactory> clientCertificateRevocation(
            @Value("${gateway.security.revocation.enabled:false}") boolean enabled,
            @Value("${gateway.security.revocation.crl-file:}") String crlFile) {
        return factory -> {
            if (!enabled) {
                return;
            }
            Ssl ssl = factory.getSsl();
            Assert.state(Ssl.isEnabled(ssl) &&
                            (ssl.getClientAuth() == Ssl.ClientAuth.WANT || ssl.getClientAuth() == Ssl.ClientAuth.NEED),
                    "Client certificate revocation requires inbound TLS with server.ssl.client-auth=want or need");
            // Boot replaces the host configuration when a named SSL bundle is reloaded.
            Assert.state(ssl.getBundle() == null && ssl.getServerNameBundles().isEmpty(),
                    "Client certificate revocation requires server.ssl key-store and trust-store settings");
            Assert.hasText(ssl.getTrustStore(), "Client certificate revocation requires server.ssl.trust-store");
            Assert.hasText(crlFile, "Client certificate revocation requires gateway.security.revocation.crl-file");
            Path crl = Path.of(crlFile).toAbsolutePath().normalize();
            Assert.state(Files.isRegularFile(crl) && Files.isReadable(crl), "Cannot read client certificate CRL: " + crl);
            factory.addConnectorCustomizers(connector -> {
                for (SSLHostConfig host : connector.findSslHostConfigs()) {
                    requireCaTrustStore(host);
                    host.setTruststoreAlgorithm("PKIX");
                    host.setCertificateRevocationListFile(crl.toString());
                }
            });
        };
    }

    private static void requireCaTrustStore(SSLHostConfig host) {
        try {
            var store = host.getTruststore();
            Assert.state(store != null && store.size() > 0, "Client certificate revocation requires a CA trust store");
            for (String alias : Collections.list(store.aliases())) {
                Assert.state(store.isCertificateEntry(alias)
                                && store.getCertificate(alias) instanceof X509Certificate certificate
                                && certificate.getBasicConstraints() >= 0,
                        "Client certificate revocation requires only CA certificates in the trust store: " + alias);
            }
        } catch (IOException | KeyStoreException e) {
            throw new IllegalStateException("Cannot inspect the client certificate trust store", e);
        }
    }
}
