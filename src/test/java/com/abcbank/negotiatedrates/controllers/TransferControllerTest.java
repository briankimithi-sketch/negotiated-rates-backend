package com.abcbank.negotiatedrates.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.abcbank.negotiatedrates.dto.DTOTransfer;
import com.abcbank.negotiatedrates.entities.Transfer;
import com.abcbank.negotiatedrates.services.TransferService;

@ExtendWith(MockitoExtension.class)
class TransferControllerTest {

    @Mock
    private TransferService transferService;

    @InjectMocks
    private TransferController controller;

    @Test
    void postTransfer_returns400WhenRateRequestIdMissing() {
        DTOTransfer dto = new DTOTransfer();
        dto.setAmount(500.0);
        dto.setSourceCurrency("KES");
        dto.setDestinationCurrency("USD");
        dto.setCreatedBy("agent1");

        var response = controller.postTransfer(dto);

        assertEquals(org.springframework.http.HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void postTransfer_returns400WhenAmountMissing() {
        DTOTransfer dto = new DTOTransfer();
        dto.setRateRequestId(10);
        dto.setSourceCurrency("KES");
        dto.setDestinationCurrency("USD");
        dto.setCreatedBy("agent1");

        var response = controller.postTransfer(dto);

        assertEquals(org.springframework.http.HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void postTransfer_returns200WhenSaved() {
        DTOTransfer dto = new DTOTransfer();
        dto.setRateRequestId(10);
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

        var response = controller.postTransfer(dto);

        assertEquals(org.springframework.http.HttpStatus.OK, response.getStatusCode());
        assertEquals(saved, response.getBody());
    }

    @Test
    void postTransfer_returns400WhenSaveFails() {
        DTOTransfer dto = new DTOTransfer();
        dto.setRateRequestId(10);
        dto.setAmount(500.0);
        dto.setSourceCurrency("KES");
        dto.setDestinationCurrency("USD");
        dto.setCreatedBy("agent1");

        when(transferService.saveTransfer(any(DTOTransfer.class)))
                .thenReturn(null);

        var response = controller.postTransfer(dto);

        assertEquals(org.springframework.http.HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
