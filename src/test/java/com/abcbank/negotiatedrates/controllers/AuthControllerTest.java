package com.abcbank.negotiatedrates.controllers;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import com.abcbank.negotiatedrates.dto.DTOAuthPayload;
import com.abcbank.negotiatedrates.dto.DTOAuthPayloadResponse;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private RestTemplate restTemplate;

    private AuthController controller;

    @BeforeEach
    void init() {
        controller = new AuthController("https://keycloak/token", "client-id", restTemplate);
    }

    @Test
    void authenticateUser_success_returnsResponseBody() {
        DTOAuthPayload payload = new DTOAuthPayload();
        payload.setUsername("user");
        payload.setPassword("pass");

        DTOAuthPayloadResponse expected = new DTOAuthPayloadResponse();
        expected.access_token = "token-123";
        when(restTemplate.exchange(
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.any(HttpMethod.class),
                org.mockito.ArgumentMatchers.any(HttpEntity.class),
                org.mockito.ArgumentMatchers.any(Class.class)))
                .thenReturn(ResponseEntity.ok(expected));

        DTOAuthPayloadResponse result = controller.authenticateUser(payload);

        assertSame(expected, result);
        verify(restTemplate).exchange(
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.any(HttpMethod.class),
                org.mockito.ArgumentMatchers.any(HttpEntity.class),
                org.mockito.ArgumentMatchers.any(Class.class));
    }

    @Test
    void authenticateUser_failure_returnsEmptyResponse() {
        DTOAuthPayload payload = new DTOAuthPayload();
        payload.setUsername("user");
        payload.setPassword("bad");

        when(restTemplate.exchange(
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.any(HttpMethod.class),
                org.mockito.ArgumentMatchers.any(HttpEntity.class),
                org.mockito.ArgumentMatchers.any(Class.class)))
                .thenThrow(new RuntimeException("400 Bad Request: invalid_grant"));

        DTOAuthPayloadResponse result = controller.authenticateUser(payload);

        assertNotNull(result);
    }
}
