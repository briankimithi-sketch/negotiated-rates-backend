
package com.abcbank.negotiatedrates.controllers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.abcbank.negotiatedrates.dto.DTORateAccept;
import com.abcbank.negotiatedrates.dto.DTORateApproval;
import com.abcbank.negotiatedrates.dto.DTORateRequest;
import com.abcbank.negotiatedrates.entities.RateRequest;
import com.abcbank.negotiatedrates.exceptions.InvalidNegotiatedRateRequestException;
import com.abcbank.negotiatedrates.exceptions.NegotiatedRateAcceptanceException;
import com.abcbank.negotiatedrates.exceptions.NegotiatedRateGrantException;
import com.abcbank.negotiatedrates.services.RateRequestService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(RateRequestController.class)
@AutoConfigureMockMvc(addFilters = false)
class RateRequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RateRequestService rateRequestService;

    @Test
    void createRateRequest_returns200WhenSaved() throws Exception {
        DTORateRequest request = new DTORateRequest();
        request.setCustId("C1001");
        request.setSourceCurrency("KES");
        request.setDestinationCurrency("USD");
        request.setAmountLimit(1000.0);

        RateRequest response = new RateRequest();
        response.setId(1);
        response.setCustId("C1001");

        org.mockito.Mockito.when(rateRequestService.saveRateRequest(org.mockito.ArgumentMatchers.any()))
                .thenReturn(response);

        mockMvc.perform(post("/negotiated-rates/api/rate-requests")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.custId").value("C1001"));
    }

    @Test
    void createRateRequest_invalidPayload_returns400() throws Exception {
        DTORateRequest request = new DTORateRequest();

        org.mockito.Mockito.when(rateRequestService.saveRateRequest(org.mockito.ArgumentMatchers.any()))
                .thenThrow(new InvalidNegotiatedRateRequestException("custId is required"));

        mockMvc.perform(post("/negotiated-rates/api/rate-requests")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isBadRequest())
               .andExpect(jsonPath("$.message").value("custId is required"))
               .andExpect(jsonPath("$.details").value("Invalid Negotiated Rate Request"));
    }

    @Test
    void approveRateRequest_returns200WhenSaved() throws Exception {
        DTORateApproval request = new DTORateApproval();
        request.setId(7);
        request.setUuid("uuid-123");
        request.setGrantedAmountLimit(500.0);
        request.setGrantedRate(1.05);
        request.setGrantedBy("mgr");
        request.setStatus((byte) 1);

        RateRequest response = new RateRequest();
        response.setId(7);
        response.setCustId("C1001");

        org.mockito.Mockito.when(rateRequestService.saveRateApproval(org.mockito.ArgumentMatchers.any()))
                .thenReturn(response);

        mockMvc.perform(post("/negotiated-rates/api/rate-requests/approval")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void approveRateRequest_notFound_returns409() throws Exception {
        DTORateApproval request = new DTORateApproval();
        request.setId(99);
        request.setUuid("wrong");

        org.mockito.Mockito.when(rateRequestService.saveRateApproval(org.mockito.ArgumentMatchers.any()))
                .thenThrow(new NegotiatedRateGrantException("RateRequest not found"));

        mockMvc.perform(post("/negotiated-rates/api/rate-requests/approval")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isConflict())
               .andExpect(jsonPath("$.message").value("RateRequest not found"))
               .andExpect(jsonPath("$.details").value("Negotiated Rate Grant Error"));
    }

    @Test
    void acceptRateRequest_returns200WhenAccepted() throws Exception {
        DTORateAccept request = new DTORateAccept();
        request.setId(123);
        request.setUuid("abc-uuid");
        request.setAction("ACCEPT");

        RateRequest response = new RateRequest();
        response.setId(123);
        response.setStatus((byte) 2);

        org.mockito.Mockito.when(rateRequestService.saveRateAccept(org.mockito.ArgumentMatchers.any()))
                .thenReturn(response);

        mockMvc.perform(post("/negotiated-rates/api/rate-requests/rate-accepting")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.status").value(2));
    }

    @Test
    void acceptRateRequest_expired_returns404() throws Exception {
        DTORateAccept request = new DTORateAccept();
        request.setId(123);
        request.setUuid("abc-uuid");
        request.setAction("ACCEPT");

        org.mockito.Mockito.when(rateRequestService.saveRateAccept(org.mockito.ArgumentMatchers.any()))
                .thenThrow(new NegotiatedRateAcceptanceException("Negotiated rate expired for ID 123"));

        mockMvc.perform(post("/negotiated-rates/api/rate-requests/rate-accepting")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isNotFound()) 
               .andExpect(jsonPath("$.message").value("Negotiated rate expired for ID 123"))
               .andExpect(jsonPath("$.details").value("Negotiated Rate Acceptance Error"));
    }
}
