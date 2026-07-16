package com.abcbank.negotiatedrates.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Timestamp;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.abcbank.negotiatedrates.dto.DTOTransfer;
import com.abcbank.negotiatedrates.entities.RateRequest;
import com.abcbank.negotiatedrates.entities.Transfer;
import com.abcbank.negotiatedrates.repo.RateRequestRepo;
import com.abcbank.negotiatedrates.repo.TransferRepo;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private RateRequestRepo rateRequestRepo;

    @Mock
    private TransferRepo transferRepo;

    @InjectMocks
    private TransferService service;

    private DTOTransfer validDto;

    @BeforeEach
    void setUp() {
        validDto = new DTOTransfer();
        validDto.setId(0);
        validDto.setRateRequestId(10);
        validDto.setAmount(500.0);
        validDto.setCreatedBy("agent1");
        validDto.setRecipientName("Jane");
        validDto.setRecipientAddress("123 St");
        validDto.setRecipientBank("Bank A");
        validDto.setRecipientBankAddress("Bank St");
        validDto.setSourceAccount("ACC1");
        validDto.setSourceCurrency("KES");
        validDto.setDestinationCurrency("USD");
    }

    @Test
    void saveTransfer_newTransfer_createsAndSaves() {
        Transfer saved = new Transfer();
        saved.setId(99);
        when(rateRequestRepo.findById(10)).thenReturn(Optional.of(new RateRequest()));
        when(transferRepo.save(any(Transfer.class))).thenAnswer(i -> i.getArgument(0));

        Transfer result = service.saveTransfer(validDto);

        assertTrue(result != null);
        assertEquals(500.0, result.getAmount());
        assertEquals("Jane", result.getRecipientName());
        assertTrue(result.getCreatedOn() != null);
        assertTrue(result.getEdittedOn() != null);
        verify(transferRepo).save(any(Transfer.class));
    }

    @Test
    void saveTransfer_updateLoadsExisting() {
        Transfer existing = new Transfer();
        existing.setId(42);
        existing.setCreatedOn(new Timestamp(System.currentTimeMillis() - 10000));

        when(transferRepo.findById(42)).thenReturn(Optional.of(existing));
        when(rateRequestRepo.findById(10)).thenReturn(Optional.of(new RateRequest()));
        when(transferRepo.save(any(Transfer.class))).thenAnswer(i -> i.getArgument(0));

        validDto.setId(42);
        validDto.setAmount(750.0);

        Transfer result = service.saveTransfer(validDto);

        assertTrue(result != null);
        assertEquals(42, result.getId());
        assertEquals(750.0, result.getAmount());
        assertTrue(result.getCreatedOn() != null);
        verify(transferRepo).findById(42);
        verify(transferRepo).save(existing);
    }

    @Test
    void saveTransfer_repoThrows_returnsNull() {
        when(rateRequestRepo.findById(10)).thenReturn(Optional.of(new RateRequest()));
        when(transferRepo.save(any(Transfer.class))).thenThrow(new RuntimeException("db down"));

        Transfer result = service.saveTransfer(validDto);

        assertNull(result);
    }

    @Test
    void saveTransfer_unknownRateRequest_setsNullRateRequest() {
        when(rateRequestRepo.findById(10)).thenReturn(Optional.empty());
        when(transferRepo.save(any(Transfer.class))).thenAnswer(i -> i.getArgument(0));

        Transfer result = service.saveTransfer(validDto);

        assertTrue(result != null);
        assertNull(result.getRateRequest());
        assertEquals("KES", result.getSourceCurrency());
        assertEquals("USD", result.getDestinationCurrency());
    }
}
