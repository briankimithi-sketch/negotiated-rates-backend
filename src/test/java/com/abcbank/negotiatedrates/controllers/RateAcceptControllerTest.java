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
import com.abcbank.negotiatedrates.dto.DTOTransfer;
import com.abcbank.negotiatedrates.entities.RateRequest;
import com.abcbank.negotiatedrates.entities.Transfer;
import com.abcbank.negotiatedrates.services.RateRequestService;
import com.abcbank.negotiatedrates.services.TransferService;

@ExtendWith(MockitoExtension.class)
class RateAcceptControllerTest {

    @Mock
    private RateRequestService rateRequestService;

    @Mock
    private TransferService transferService;

    @InjectMocks
    private RateAcceptController controller;

    @Test
    void getPendingAccept_returns200WhenFound() {
        RateRequest approved = new RateRequest();
        approved.setId(7);
        approved.setCustId("CUST999");
        approved.setStatus((byte) 1);

        when(rateRequestService.findPendingCustomerRateAccept("CUST999"))
                .thenReturn(Optional.of(approved));

        var response = controller.getPendingAccept("CUST999");

        assertEquals(org.springframework.http.HttpStatus.OK, response.getStatusCode());
        assertEquals(approved, response.getBody());
        verify(rateRequestService).findPendingCustomerRateAccept("CUST999");
    }

    @Test
    void getPendingAccept_returns404WhenNotFound() {
        when(rateRequestService.findPendingCustomerRateAccept("CUST999"))
                .thenReturn(Optional.empty());

        var response = controller.getPendingAccept("CUST999");

        assertEquals(org.springframework.http.HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void acceptOrReject_acceptAction_returns200() {
        DTORateAccept dto = new DTORateAccept();
        dto.setId(7);
        dto.setUuid("u");
        dto.setCustId("CUST999");
        dto.setAction("Accept");

        RateRequest updated = new RateRequest();
        updated.setId(7);
        updated.setStatus((byte) 2);

        when(rateRequestService.saveRateAccept(any(DTORateAccept.class)))
                .thenReturn(Optional.of(updated));

        var response = controller.acceptOrReject(dto);

        assertEquals(org.springframework.http.HttpStatus.OK, response.getStatusCode());
        assertEquals(updated, response.getBody());
        verify(rateRequestService).saveRateAccept(dto);
    }

    @Test
    void acceptOrReject_rejectAction_returns200() {
        DTORateAccept dto = new DTORateAccept();
        dto.setId(7);
        dto.setUuid("u");
        dto.setCustId("CUST999");
        dto.setAction("Reject");

        RateRequest updated = new RateRequest();
        updated.setId(7);
        updated.setStatus((byte) 0);

        when(rateRequestService.saveRateAccept(any(DTORateAccept.class)))
                .thenReturn(Optional.of(updated));

        var response = controller.acceptOrReject(dto);

        assertEquals(org.springframework.http.HttpStatus.OK, response.getStatusCode());
        assertEquals(updated, response.getBody());
    }

    @Test
    void acceptOrReject_invalidInput_returns400() {
        DTORateAccept dto = new DTORateAccept();
        dto.setId(0);

        when(rateRequestService.saveRateAccept(any(DTORateAccept.class)))
                .thenReturn(Optional.empty());

        var response = controller.acceptOrReject(dto);

        assertEquals(org.springframework.http.HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void acceptOrRejectByPath_accept_returns200() {
        RateRequest approved = new RateRequest();
        approved.setId(7);
        approved.setUuid("uuid-123");
        approved.setCustId("CUST999");
        approved.setStatus((byte) 1);

        when(rateRequestService.findPendingCustomerRateAccept("CUST999"))
                .thenReturn(Optional.of(approved));

        RateRequest updated = new RateRequest();
        updated.setId(7);
        updated.setStatus((byte) 2);

        when(rateRequestService.saveRateAccept(any(DTORateAccept.class)))
                .thenReturn(Optional.of(updated));

        var response = controller.acceptOrRejectByPath("CUST999", "Accept");

        assertEquals(org.springframework.http.HttpStatus.OK, response.getStatusCode());
        assertEquals(updated, response.getBody());
    }

    @Test
    void acceptOrRejectByPath_reject_returns200() {
        RateRequest approved = new RateRequest();
        approved.setId(7);
        approved.setUuid("uuid-123");
        approved.setCustId("CUST999");
        approved.setStatus((byte) 1);

        when(rateRequestService.findPendingCustomerRateAccept("CUST999"))
                .thenReturn(Optional.of(approved));

        RateRequest updated = new RateRequest();
        updated.setId(7);
        updated.setStatus((byte) 0);

        when(rateRequestService.saveRateAccept(any(DTORateAccept.class)))
                .thenReturn(Optional.of(updated));

        var response = controller.acceptOrRejectByPath("CUST999", "Reject");

        assertEquals(org.springframework.http.HttpStatus.OK, response.getStatusCode());
        assertEquals(updated, response.getBody());
    }

    @Test
    void acceptOrRejectByPath_noPending_returns400() {
        when(rateRequestService.findPendingCustomerRateAccept("CUST999"))
                .thenReturn(Optional.empty());

        var response = controller.acceptOrRejectByPath("CUST999", "Accept");

        assertEquals(org.springframework.http.HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void postTransfer_returns200WhenSaved() {
        RateRequest approved = new RateRequest();
        approved.setId(7);
        approved.setUuid("uuid-123");
        approved.setCustId("CUST999");
        approved.setStatus((byte) 1);

        when(rateRequestService.findPendingCustomerRateAccept("CUST999"))
                .thenReturn(Optional.of(approved));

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

        var response = controller.postTransfer("CUST999", dto);

        assertEquals(org.springframework.http.HttpStatus.OK, response.getStatusCode());
        assertEquals(saved, response.getBody());
        verify(transferService).saveTransfer(any(DTOTransfer.class));
    }

    @Test
    void postTransfer_returns400WhenNoPendingApproval() {
        when(rateRequestService.findPendingCustomerRateAccept("CUST999"))
                .thenReturn(Optional.empty());

        DTOTransfer dto = new DTOTransfer();
        dto.setAmount(500.0);

        var response = controller.postTransfer("CUST999", dto);

        assertEquals(org.springframework.http.HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
