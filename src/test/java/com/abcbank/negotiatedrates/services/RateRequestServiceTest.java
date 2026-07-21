package com.abcbank.negotiatedrates.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Timestamp;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.abcbank.negotiatedrates.dto.DTORateAccept;
import com.abcbank.negotiatedrates.dto.DTORateApproval;
import com.abcbank.negotiatedrates.dto.DTORateRequest;
import com.abcbank.negotiatedrates.entities.RateRequest;
import com.abcbank.negotiatedrates.exceptions.InvalidNegotiatedRateRequestException;
import com.abcbank.negotiatedrates.exceptions.NegotiatedRateGrantException;
import com.abcbank.negotiatedrates.exceptions.NegotiatedRateAcceptanceException;
import com.abcbank.negotiatedrates.repo.RateRequestRepo;

@ExtendWith(MockitoExtension.class)
class RateRequestServiceTest {

    private static final byte STATUS_PENDING = 0;
    private static final byte STATUS_APPROVED = 1;
    private static final byte STATUS_ACCEPTED = 2;

    @Mock
    private RateRequestRepo rateRequestRepo;

    @InjectMocks
    private RateRequestService service;

    private DTORateRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new DTORateRequest();
        validRequest.setCustId("C1001");
        validRequest.setSourceCurrency("KES");
        validRequest.setDestinationCurrency("USD");
        validRequest.setAmountLimit(1000.0);
        validRequest.setRequestedRate(1.0);
        validRequest.setRequestedBy("agent1");
        validRequest.setTransferType("SWIFT");
        validRequest.setCustomerName("John Doe");
        validRequest.setNotificationEmail("john@example.com");
    }

    @Test
    void saveRateRequest_newRequest_generatesUuidAndPendingStatus() {
        when(rateRequestRepo.save(any(RateRequest.class))).thenAnswer(i -> i.getArgument(0));

        RateRequest entity = service.saveRateRequest(validRequest);

        verify(rateRequestRepo).save(any(RateRequest.class));
        assertEquals(STATUS_PENDING, entity.getStatus());
        assertEquals("C1001", entity.getCustId());
        assertEquals(1000.0, entity.getRequestedAmountLimit());
        assertNotNull(entity.getUuid());
        assertNotNull(entity.getCreatedOn());
        assertNotNull(entity.getEdittedOn());
    }

    @Test
    void saveRateRequest_updateWithMismatchedUuid_throwsException() {
        int existingId = 5;
        RateRequest existing = new RateRequest();
        existing.setId(existingId);
        existing.setUuid("original-uuid");

        when(rateRequestRepo.findById(existingId)).thenReturn(Optional.of(existing));

        validRequest.setId(existingId);
        validRequest.setUuid("different-uuid");

        assertThrows(InvalidNegotiatedRateRequestException.class,
                () -> service.saveRateRequest(validRequest));
        verify(rateRequestRepo, never()).save(any());
    }

    @Test
    void saveRateRequest_missingCustId_throwsException() {
        validRequest.setCustId(null);
        assertThrows(InvalidNegotiatedRateRequestException.class,
                () -> service.saveRateRequest(validRequest));
        verify(rateRequestRepo, never()).save(any());
    }

    @Test
    void saveRateRequest_amountBelowThreshold_throwsException() {
        validRequest.setAmountLimit(0.05);
        assertThrows(InvalidNegotiatedRateRequestException.class,
                () -> service.saveRateRequest(validRequest));
        verify(rateRequestRepo, never()).save(any());
    }

    @Test
    void saveRateApproval_entityNotFound_throwsException() {
        DTORateApproval approval = new DTORateApproval();
        approval.setId(7);
        approval.setUuid("u");

        when(rateRequestRepo.findById(7)).thenReturn(Optional.empty());

        assertThrows(NegotiatedRateGrantException.class,
                () -> service.saveRateApproval(approval));
    }

    @Test
    void saveRateAccept_acceptAction_setsAcceptedStatus() {
        DTORateAccept dto = new DTORateAccept();
        dto.setId(7);
        dto.setUuid("matching-uuid");
        dto.setAction("ACCEPT");

        RateRequest existing = new RateRequest();
        existing.setId(7);
        existing.setUuid("matching-uuid");
        existing.setStatus(STATUS_APPROVED);

        when(rateRequestRepo.findById(7)).thenReturn(Optional.of(existing));
        when(rateRequestRepo.save(any(RateRequest.class))).thenAnswer(i -> i.getArgument(0));

        RateRequest result = service.saveRateAccept(dto);

        assertEquals(STATUS_ACCEPTED, result.getStatus());
        verify(rateRequestRepo).save(existing);
    }

    @Test
    void saveRateAccept_invalidAction_throwsException() {
        DTORateAccept dto = new DTORateAccept();
        dto.setId(7);
        dto.setUuid("matching-uuid");
        dto.setAction("INVALID");

        RateRequest existing = new RateRequest();
        existing.setId(7);
        existing.setUuid("matching-uuid");
        existing.setStatus(STATUS_APPROVED);

        when(rateRequestRepo.findById(7)).thenReturn(Optional.of(existing));

        assertThrows(InvalidNegotiatedRateRequestException.class,
                () -> service.saveRateAccept(dto));
    }

    @Test
    void findPendingCustomerRateAccept_returnsFirstApproved() {
        RateRequest approved = new RateRequest();
        approved.setId(2);

        when(rateRequestRepo.findByCustIdAndStatus("C1001", STATUS_APPROVED))
                .thenReturn(java.util.List.of(approved));

        RateRequest result = service.findPendingCustomerRateAccept("C1001");

        assertEquals(2, result.getId());
    }

    @Test
    void findPendingCustomerRateAccept_noneFound_throwsException() {
        when(rateRequestRepo.findByCustIdAndStatus("C1001", STATUS_APPROVED))
                .thenReturn(java.util.List.of());

        assertThrows(NegotiatedRateAcceptanceException.class,
                () -> service.findPendingCustomerRateAccept("C1001"));
    }
}
