package com.abcbank.negotiatedrates.controllers;

import static org.mockito.Mockito.mock;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.abcbank.negotiatedrates.dto.DTORateApproval;
import com.abcbank.negotiatedrates.dto.DTORateRequest;
import com.abcbank.negotiatedrates.entities.RateRequest;
import com.abcbank.negotiatedrates.services.RateRequestService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(RateRequestController.class)
@Import(RateRequestControllerTest.TestMocks.class)
class RateRequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RateRequestService rateRequestService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @TestConfiguration
    static class TestMocks {
        @Bean
        RateRequestService rateRequestService() {
            return mock(RateRequestService.class);
        }
    }

    @Test
    void createRateRequest_returns200WhenSaved() throws Exception {
        DTORateRequest dto = new DTORateRequest();
        dto.setCustId("C1001");
        dto.setSourceCurrency("KES");
        dto.setDestinationCurrency("USD");
        dto.setAmountLimit(1000.0);

        RateRequest saved = new RateRequest();
        saved.setId(1);
        saved.setCustId("C1001");

        when(rateRequestService.saveRateRequest(any(DTORateRequest.class)))
                .thenReturn(Optional.of(saved));

        mockMvc.perform(post("/negotiated-rates/api/rate-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void createRateRequest_returns400WhenEmpty() throws Exception {
        DTORateRequest dto = new DTORateRequest();

        when(rateRequestService.saveRateRequest(any(DTORateRequest.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(post("/negotiated-rates/api/rate-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void approveRateRequest_returns200WhenSaved() throws Exception {
        DTORateApproval dto = new DTORateApproval();
        dto.setId(7);
        dto.setUuid("u");
        dto.setGrantedAmountLimit(500.0);
        dto.setGrantedRate(1.0);
        dto.setGrantedBy("mgr");
        dto.setStatus((byte) 1);

        RateRequest saved = new RateRequest();
        saved.setId(7);

        when(rateRequestService.saveRateApproval(any(DTORateApproval.class)))
                .thenReturn(Optional.of(saved));

        mockMvc.perform(post("/negotiated-rates/api/rate-requests/approval")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void approveRateRequest_returns400WhenEmpty() throws Exception {
        DTORateApproval dto = new DTORateApproval();
        dto.setId(0);

        when(rateRequestService.saveRateApproval(any(DTORateApproval.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(post("/negotiated-rates/api/rate-requests/approval")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }
}
