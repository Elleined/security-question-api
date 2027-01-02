package com.elleined.security_question_api.config;

import org.junit.jupiter.api.Test;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class CORSConfigTest {

    @Test
    void addCorsMappings_configuresAllowedOriginsMethodsHeadersAndCredentials() {
        // Arrange
        List<String> origins = List.of("http://localhost:3000", "http://localhost:5173");
        List<String> methods = List.of("GET", "POST", "PATCH");
        CORSConfig config = new CORSConfig(origins, methods);
        TestCorsRegistry registry = new TestCorsRegistry();

        // Act
        config.addCorsMappings(registry);

        // Assert
        CorsConfiguration cors = registry.getRegisteredConfigurations().get("/**");
        assertThat(cors).isNotNull();
        assertThat(cors.getAllowedOrigins()).containsExactly("http://localhost:3000", "http://localhost:5173");
        assertThat(cors.getAllowedMethods()).containsExactly("GET", "POST", "PATCH");
        assertThat(cors.getAllowedMethods()).doesNotContain("PUT", "DELETE");
        assertThat(cors.getAllowedHeaders()).containsExactly("*");
        assertThat(cors.getAllowCredentials()).isTrue();
        assertThat(cors.getMaxAge()).isEqualTo(3600L);
    }

    private static final class TestCorsRegistry extends CorsRegistry {
        Map<String, CorsConfiguration> getRegisteredConfigurations() {
            return super.getCorsConfigurations();
        }
    }
}
