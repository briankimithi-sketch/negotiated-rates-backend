package com.abcbank.negotiatedrates.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.abcbank.negotiatedrates.dto.DTOAuthPayload;
import com.abcbank.negotiatedrates.dto.DTOAuthPayloadResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
public class AuthController {

	private final String keyCloakUrl;
	private final String keyCloakClientId;
	private final RestTemplate restTemplate;

	public AuthController(
			@Value("${params.keycloak.config.token-url}") String keyCloakUrl,
			@Value("${params.keycloak.config.client-id}") String keyCloakClientId,
			RestTemplate restTemplate) {
		this.keyCloakUrl = keyCloakUrl;
		this.keyCloakClientId = keyCloakClientId;
		this.restTemplate = restTemplate;
	}

	@PostMapping("/negotiated-rates/api/auth-token")
	public DTOAuthPayloadResponse authenticateUser(@RequestBody DTOAuthPayload authPayload) {
		HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
        map.add("client_id", keyCloakClientId);
        map.add("username", authPayload.getUsername());
        map.add("password", authPayload.getPassword());
        map.add("grant_type", "password");

        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(map, headers);
        try {
            ResponseEntity<DTOAuthPayloadResponse> response = restTemplate.exchange(
					keyCloakUrl, HttpMethod.POST, entity, DTOAuthPayloadResponse.class);
			return response.getBody();
        } catch (Exception exception) {
            log.info(exception.getLocalizedMessage());
            String responseError = exception.getLocalizedMessage().replace("400 Bad Request: ", "");
            log.error(responseError);
            return new DTOAuthPayloadResponse();
        }
	}
}
