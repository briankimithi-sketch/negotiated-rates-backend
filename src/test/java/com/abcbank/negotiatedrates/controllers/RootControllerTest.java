package com.abcbank.negotiatedrates.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

class RootControllerTest {

    private final RootController controller = new RootController();

    @Test
    void root_returnsOkWithRunningMessage() {
        ResponseEntity<String> response = controller.root();
        assertEquals(200, response.getStatusCode().value());
        assertEquals("Negotiated Rates API is running.", response.getBody());
    }
}
