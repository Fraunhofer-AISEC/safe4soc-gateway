package de.fraunhofer.aisec.s4sgateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.web.DefaultSecurityFilterChain;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
public class DisabledSecurityConfig {
    @Bean
    @Order(0)
    SecurityFilterChain disabledGatewaySecurity(@Value("${gateway.security.enabled:true}") String enabled) {
        // Select the empty chain at runtime so the same native image supports both modes.
        return new DefaultSecurityFilterChain(request -> "false".equalsIgnoreCase(enabled));
    }
}
