package com.abcbank.negotiatedrates.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityScheme;

class OpenAPI30ConfigurationTest {

    @Test
    void customizeOpenAPI_registersBearerJwtSecurityScheme() {
        OpenAPI api = new OpenAPI30Configuration().customizeOpenAPI();

        assertNotNull(api.getComponents());
        SecurityScheme scheme = api.getComponents().getSecuritySchemes().get("bearerAuth");
        assertNotNull(scheme);
        assertEquals(SecurityScheme.Type.HTTP, scheme.getType());
        assertEquals("bearer", scheme.getScheme());
        assertEquals("JWT", scheme.getBearerFormat());
        assertNotNull(api.getSecurity());
    }
}
