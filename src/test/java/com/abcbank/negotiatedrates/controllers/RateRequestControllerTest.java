package com.abcbank.negotiatedrates.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.abcbank.negotiatedrates.dto.DTORateAccept;
import com.abcbank.negotiatedrates.dto.DTORateApproval;
import com.abcbank.negotiatedrates.dto.DTORateRequest;
import com.abcbank.negotiatedrates.dto.DTOResponse;
import com.abcbank.negotiatedrates.entities.RateRequest;
import com.abcbank.negotiatedrates.services.RateRequestService;

@ExtendWith(MockitoExtension.class)
class RateRequestControllerTest {

    @Mock
    private RateRequestService rateRequestService;

    @InjectMocks
    private RateRequestController controller;

    @Test
    void createRateRequest_returns200WhenSaved() {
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

        var response = controller.createRateRequest(dto);

        assertEquals(saved, response.getBody());
    }

    @Test
    void createRateRequest_returns400WhenEmpty() {
        DTORateRequest dto = new DTORateRequest();

        when(rateRequestService.saveRateRequest(any(DTORateRequest.class)))
                .thenReturn(Optional.empty());

        var response = controller.createRateRequest(dto);

        assertEquals(org.springframework.http.HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void approveRateRequest_returns200WhenSaved() {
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

        var response = controller.approveRateRequest(dto);

        assertEquals(saved, response.getBody());
    }

    @Test
    void approveRateRequest_returns400WhenEmpty() {
        DTORateApproval dto = new DTORateApproval();
        dto.setId(0);

        when(rateRequestService.saveRateApproval(any(DTORateApproval.class)))
                .thenReturn(Optional.empty());

        var response = controller.approveRateRequest(dto);

        assertEquals(org.springframework.http.HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void rateAccepting_returns200WhenAccepted() {
        DTORateAccept dto = new DTORateAccept();
        dto.setId(7);
        dto.setUuid("u");
        dto.setAction("ACCEPT");

        RateRequest saved = new RateRequest();
        saved.setId(7);
        saved.setStatus((byte) 2);

        when(rateRequestService.saveRateAccept(any(DTORateAccept.class)))
                .thenReturn(Optional.of(saved));

        var response = controller.acceptRateRequest(dto);

        assertEquals(saved, response.getBody());
    }

    @Test
    void rateAccepting_returns400WhenRejected() {
        DTORateAccept dto = new DTORateAccept();
        dto.setId(7);
        dto.setUuid("u");
        dto.setAction("REJECT");

        RateRequest saved = new RateRequest();
        saved.setId(7);
        saved.setStatus((byte) 0);

        when(rateRequestService.saveRateAccept(any(DTORateAccept.class)))
                .thenReturn(Optional.of(saved));

        var response = controller.acceptRateRequest(dto);

        assertEquals(saved, response.getBody());
    }

    @Test
    void rateAccepting_returns400WhenEmpty() {
        DTORateAccept dto = new DTORateAccept();
        dto.setId(0);

        when(rateRequestService.saveRateAccept(any(DTORateAccept.class)))
                .thenReturn(Optional.empty());

        var response = controller.acceptRateRequest(dto);

        assertEquals(org.springframework.http.HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
