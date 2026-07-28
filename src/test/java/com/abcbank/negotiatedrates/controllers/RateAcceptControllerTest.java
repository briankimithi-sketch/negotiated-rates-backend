package com.abcbank.negotiatedrates.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
import com.abcbank.negotiatedrates.dto.DTOTransfer;
import com.abcbank.negotiatedrates.entities.RateRequest;
import com.abcbank.negotiatedrates.entities.Transfer;
import com.abcbank.negotiatedrates.exceptions.InvalidNegotiatedRateRequestException;
import com.abcbank.negotiatedrates.exceptions.NegotiatedRateAcceptanceException;
import com.abcbank.negotiatedrates.services.RateRequestService;
import com.abcbank.negotiatedrates.services.TransferService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(RateAcceptController.class)
@AutoConfigureMockMvc(addFilters = false)
class RateAcceptControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RateRequestService rateRequestService;

    @MockBean
    private TransferService transferService;

    @Test
    void getPendingAccept_returns200WhenFound() throws Exception {
        RateRequest approved = new RateRequest();
        approved.setId(7);
        approved.setCustId("CUST999");
        approved.setStatus((byte) 1);

        when(rateRequestService.findPendingCustomerRateAccept("CUST999"))
                .thenReturn(approved);

        mockMvc.perform(get("/negotiated-rates/api/rate-accepting/CUST999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.custId").value("CUST999"))
                .andExpect(jsonPath("$.status").value(1));

        verify(rateRequestService).findPendingCustomerRateAccept("CUST999");
    }

    @Test
    void getPendingAccept_returns404WhenNotFound() throws Exception {
        when(rateRequestService.findPendingCustomerRateAccept("CUST999"))
                .thenThrow(new NegotiatedRateAcceptanceException("No pending accept found"));

        mockMvc.perform(get("/negotiated-rates/api/rate-accepting/CUST999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No pending accept found"))
                .andExpect(jsonPath("$.details").value("Negotiated Rate Acceptance Error"));

        verify(rateRequestService).findPendingCustomerRateAccept("CUST999");
    }

    @Test
    void acceptOrReject_acceptAction_returns200() throws Exception {
        DTORateAccept dto = new DTORateAccept();
        dto.setId(7);
        dto.setUuid("u");
        dto.setCustId("CUST999");
        dto.setAction("Accept");

        RateRequest updated = new RateRequest();
        updated.setId(7);
        updated.setStatus((byte) 2);

        when(rateRequestService.saveRateAccept(any(DTORateAccept.class)))
                .thenReturn(updated);

        mockMvc.perform(post("/negotiated-rates/api/rate-accepting")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.status").value(2));

        verify(rateRequestService).saveRateAccept(any(DTORateAccept.class));
    }

    @Test
    void acceptOrReject_rejectAction_returns200() throws Exception {
        DTORateAccept dto = new DTORateAccept();
        dto.setId(7);
        dto.setUuid("u");
        dto.setCustId("CUST999");
        dto.setAction("Reject");

        RateRequest updated = new RateRequest();
        updated.setId(7);
        updated.setStatus((byte) 0);

        when(rateRequestService.saveRateAccept(any(DTORateAccept.class)))
                .thenReturn(updated);

        mockMvc.perform(post("/negotiated-rates/api/rate-accepting")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.status").value(0));

        verify(rateRequestService).saveRateAccept(any(DTORateAccept.class));
    }

    @Test
    void acceptOrReject_invalidInput_returns400() throws Exception {
        DTORateAccept dto = new DTORateAccept();
        dto.setId(0);

        when(rateRequestService.saveRateAccept(any(DTORateAccept.class)))
                .thenThrow(new InvalidNegotiatedRateRequestException("Invalid accept payload"));

        mockMvc.perform(post("/negotiated-rates/api/rate-accepting")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid accept payload"))
                .andExpect(jsonPath("$.details").value("Invalid Negotiated Rate Request"));

        verify(rateRequestService).saveRateAccept(any(DTORateAccept.class));
    }

    @Test
    void postTransfer_returns200WhenSaved() throws Exception {
        RateRequest approved = new RateRequest();
        approved.setId(7);
        approved.setUuid("uuid-123");
        approved.setCustId("CUST999");
        approved.setStatus((byte) 1);

        when(rateRequestService.findPendingCustomerRateAccept("CUST999"))
                .thenReturn(approved);

        DTOTransfer dto = new DTOTransfer();
        dto.setAmount(500.0);
        dto.setSourceAccount("ACC1");
        dto.setSourceCurrency("KES");
        dto.setDestinationCurrency("USD");
        dto.setRecipientName("Jane");
        dto.setRecipientAddress("123 St");
        dto.setRecipientBank("Bank A");
        dto.setRecipientBankAddress("Bank St");
        dto.setCreatedBy("agent1");

        Transfer saved = new Transfer();
        saved.setId(99);
        saved.setAmount(500.0);

        when(transferService.saveTransfer(any(DTOTransfer.class)))
                .thenReturn(saved);

        mockMvc.perform(post("/negotiated-rates/api/rate-accepting/CUST999/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(99))
                .andExpect(jsonPath("$.amount").value(500.0));

        verify(rateRequestService).findPendingCustomerRateAccept("CUST999");
        verify(transferService).saveTransfer(any(DTOTransfer.class));
    }

    @Test
    void postTransfer_returns404WhenNoPendingApproval() throws Exception {
        when(rateRequestService.findPendingCustomerRateAccept("CUST999"))
                .thenThrow(new NegotiatedRateAcceptanceException("No pending approval"));

        DTOTransfer dto = new DTOTransfer();
        dto.setAmount(500.0);

        mockMvc.perform(post("/negotiated-rates/api/rate-accepting/CUST999/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No pending approval"))
                .andExpect(jsonPath("$.details").value("Negotiated Rate Acceptance Error"));

        verify(rateRequestService).findPendingCustomerRateAccept("CUST999");
    }
}
