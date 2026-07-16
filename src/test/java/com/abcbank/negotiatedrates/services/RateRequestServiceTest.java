
package com.abcbank.negotiatedrates.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Timestamp;
import java.util.List;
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
import com.abcbank.negotiatedrates.exceptions.BadRequestException;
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
        validRequest.setId(0);
        validRequest.setCustId("C1001");
        validRequest.setSourceCurrency("KES");
        validRequest.setDestinationCurrency("USD");
        validRequest.setAmountLimit(1000.0);
        validRequest.setRequestedRate(1.0);
        validRequest.setRequestedBy("agent1");
        validRequest.setTransferType("SWIFT");
        validRequest.setCustomerName("John Doe");
        validRequest.setNotificationEmail("john@example.com");
        validRequest.setUuid("");
    }

    @Test
    void saveRateRequest_newRequest_generatesUuidAndPendingStatus() {
        RateRequest saved = new RateRequest();
        saved.setId(1);
        when(rateRequestRepo.save(any(RateRequest.class))).thenAnswer(i -> i.getArgument(0));

        Optional<RateRequest> result = service.saveRateRequest(validRequest);

        assertTrue(result.isPresent());
        RateRequest entity = result.get();
        verify(rateRequestRepo).save(any(RateRequest.class));
        assertEquals(STATUS_PENDING, entity.getStatus());
        assertEquals("C1001", entity.getCustId());
        assertEquals(1000.0, entity.getRequestedAmountLimit());
        assertTrue(entity.getUuid() != null && !entity.getUuid().isEmpty());
        assertTrue(entity.getCreatedOn() != null);
        assertTrue(entity.getEdittedOn() != null);
    }

    @Test
    void saveRateRequest_updateWithMatchingUuid_updatesExisting() {
        int existingId = 5;
        String uuid = UUID.randomUUID().toString();
        RateRequest existing = new RateRequest();
        existing.setId(existingId);
        existing.setUuid(uuid);
        existing.setStatus(STATUS_PENDING);

        when(rateRequestRepo.findById(existingId)).thenReturn(Optional.of(existing));
        when(rateRequestRepo.save(any(RateRequest.class))).thenAnswer(i -> i.getArgument(0));

        validRequest.setId(existingId);
        validRequest.setUuid(uuid);
        validRequest.setAmountLimit(2000.0);

        Optional<RateRequest> result = service.saveRateRequest(validRequest);

        assertTrue(result.isPresent());
        assertEquals(existingId, result.get().getId());
        assertEquals(2000.0, result.get().getRequestedAmountLimit());
        verify(rateRequestRepo).save(existing);
    }

    @Test
    void saveRateRequest_updateWithMismatchedUuid_throwsIllegalState() {
        int existingId = 5;
        RateRequest existing = new RateRequest();
        existing.setId(existingId);
        existing.setUuid("original-uuid");

        when(rateRequestRepo.findById(existingId)).thenReturn(Optional.of(existing));

        validRequest.setId(existingId);
        validRequest.setUuid("different-uuid");

        assertThrows(IllegalStateException.class, () -> service.saveRateRequest(validRequest));
        verify(rateRequestRepo, never()).save(any());
    }

    @Test
    void saveRateRequest_missingCustId_throwsBadRequest() {
        validRequest.setCustId(null);

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> service.saveRateRequest(validRequest));
        assertTrue(ex.getMessage().contains("custId"));
        verify(rateRequestRepo, never()).save(any());
    }

    @Test
    void saveRateRequest_missingCurrencies_throwsBadRequest() {
        validRequest.setSourceCurrency(null);

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> service.saveRateRequest(validRequest));
        assertTrue(ex.getMessage().contains("sourceCurrency"));
        verify(rateRequestRepo, never()).save(any());
    }

    @Test
    void saveRateRequest_amountBelowThreshold_throwsBadRequest() {
        validRequest.setAmountLimit(0.05);

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> service.saveRateRequest(validRequest));
        assertTrue(ex.getMessage().contains("at least 0.1"));
        verify(rateRequestRepo, never()).save(any());
    }

    @Test
    void saveRateRequest_nullAmount_throwsBadRequest() {
        validRequest.setAmountLimit(null);

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> service.saveRateRequest(validRequest));
        assertTrue(ex.getMessage().contains("amountLimit"));
        verify(rateRequestRepo, never()).save(any());
    }

    @Test
    void saveRateRequest_repoThrows_returnsEmpty() {
        when(rateRequestRepo.save(any(RateRequest.class))).thenThrow(new RuntimeException("db down"));

        Optional<RateRequest> result = service.saveRateRequest(validRequest);

        assertFalse(result.isPresent());
    }

    @Test
    void saveRateApproval_idNotPositive_returnsEmpty() {
        DTORateApproval approval = new DTORateApproval();
        approval.setId(0);

        Optional<RateRequest> result = service.saveRateApproval(approval);

        assertFalse(result.isPresent());
        verify(rateRequestRepo, never()).save(any());
    }

    @Test
    void saveRateApproval_entityNotFound_returnsEmpty() {
        DTORateApproval approval = new DTORateApproval();
        approval.setId(7);
        approval.setUuid("u");
        approval.setGrantedAmountLimit(500.0);
        approval.setGrantedRate(1.0);
        approval.setGrantedBy("mgr");
        approval.setStatus(STATUS_APPROVED);

        when(rateRequestRepo.findById(7)).thenReturn(Optional.empty());

        Optional<RateRequest> result = service.saveRateApproval(approval);

        assertFalse(result.isPresent());
        verify(rateRequestRepo, never()).save(any());
    }

    @Test
    void saveRateApproval_uuidMismatch_returnsEmpty() {
        DTORateApproval approval = new DTORateApproval();
        approval.setId(7);
        approval.setUuid("provided-uuid");
        approval.setGrantedAmountLimit(500.0);
        approval.setGrantedRate(1.0);
        approval.setGrantedBy("mgr");
        approval.setStatus(STATUS_APPROVED);

        RateRequest existing = new RateRequest();
        existing.setId(7);
        existing.setUuid("stored-uuid");

        when(rateRequestRepo.findById(7)).thenReturn(Optional.of(existing));

        Optional<RateRequest> result = service.saveRateApproval(approval);

        assertFalse(result.isPresent());
        verify(rateRequestRepo, never()).save(any());
    }

    @Test
    void saveRateApproval_valid_setsGrantedFieldsAndSaves() {
        DTORateApproval approval = new DTORateApproval();
        approval.setId(7);
        approval.setUuid("matching-uuid");
        approval.setGrantedAmountLimit(500.0);
        approval.setGrantedRate(1.05);
        approval.setGrantedBy("mgr");
        approval.setStatus(STATUS_APPROVED);

        RateRequest existing = new RateRequest();
        existing.setId(7);
        existing.setUuid("matching-uuid");
        existing.setCreatedOn(new Timestamp(System.currentTimeMillis() - 10000));

        when(rateRequestRepo.findById(7)).thenReturn(Optional.of(existing));
        when(rateRequestRepo.save(any(RateRequest.class))).thenAnswer(i -> i.getArgument(0));

        Optional<RateRequest> result = service.saveRateApproval(approval);

        assertTrue(result.isPresent());
        RateRequest saved = result.get();
        assertEquals(500.0, saved.getGrantedAmountLimit());
        assertEquals(1.05, saved.getGrantedRate());
        assertEquals("mgr", saved.getGrantedBy());
        assertEquals(STATUS_APPROVED, saved.getStatus());
        assertEquals(existing.getCreatedOn(), saved.getCreatedOn());
        assertTrue(saved.getEdittedOn() != null);
        verify(rateRequestRepo).save(existing);
    }

    @Test
    void saveRateApproval_repoThrows_returnsEmpty() {
        DTORateApproval approval = new DTORateApproval();
        approval.setId(7);
        approval.setUuid("matching-uuid");
        approval.setGrantedAmountLimit(500.0);
        approval.setGrantedRate(1.0);
        approval.setGrantedBy("mgr");
        approval.setStatus(STATUS_APPROVED);

        RateRequest existing = new RateRequest();
        existing.setId(7);
        existing.setUuid("matching-uuid");

        when(rateRequestRepo.findById(7)).thenReturn(Optional.of(existing));
        when(rateRequestRepo.save(any(RateRequest.class))).thenThrow(new RuntimeException("db down"));

        Optional<RateRequest> result = service.saveRateApproval(approval);

        assertFalse(result.isPresent());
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
        existing.setCreatedOn(new Timestamp(System.currentTimeMillis() - 10000));

        when(rateRequestRepo.findById(7)).thenReturn(Optional.of(existing));
        when(rateRequestRepo.save(any(RateRequest.class))).thenAnswer(i -> i.getArgument(0));

        Optional<RateRequest> result = service.saveRateAccept(dto);

        assertTrue(result.isPresent());
        assertEquals(STATUS_ACCEPTED, result.get().getStatus());
        verify(rateRequestRepo).save(existing);
    }

    @Test
    void saveRateAccept_rejectAction_setsPendingStatus() {
        DTORateAccept dto = new DTORateAccept();
        dto.setId(7);
        dto.setUuid("matching-uuid");
        dto.setAction("REJECT");

        RateRequest existing = new RateRequest();
        existing.setId(7);
        existing.setUuid("matching-uuid");
        existing.setStatus(STATUS_APPROVED);
        existing.setCreatedOn(new Timestamp(System.currentTimeMillis() - 10000));

        when(rateRequestRepo.findById(7)).thenReturn(Optional.of(existing));
        when(rateRequestRepo.save(any(RateRequest.class))).thenAnswer(i -> i.getArgument(0));

        Optional<RateRequest> result = service.saveRateAccept(dto);

        assertTrue(result.isPresent());
        assertEquals(STATUS_PENDING, result.get().getStatus());
        verify(rateRequestRepo).save(existing);
    }

    @Test
    void saveRateAccept_invalidAction_returnsEmpty() {
        DTORateAccept dto = new DTORateAccept();
        dto.setId(7);
        dto.setUuid("matching-uuid");
        dto.setAction("INVALID");

        RateRequest existing = new RateRequest();
        existing.setId(7);
        existing.setUuid("matching-uuid");
        existing.setStatus(STATUS_APPROVED);

        when(rateRequestRepo.findById(7)).thenReturn(Optional.of(existing));

        Optional<RateRequest> result = service.saveRateAccept(dto);

        assertFalse(result.isPresent());
        verify(rateRequestRepo, never()).save(any());
    }

    @Test
    void saveRateAccept_missingAction_returnsEmpty() {
        DTORateAccept dto = new DTORateAccept();
        dto.setId(7);
        dto.setUuid("matching-uuid");

        Optional<RateRequest> result = service.saveRateAccept(dto);

        assertFalse(result.isPresent());
        verify(rateRequestRepo, never()).save(any());
    }

    @Test
    void findPendingCustomerRateRequest_returnsFirstPending() {
        RateRequest pending = new RateRequest();
        pending.setId(1);
        when(rateRequestRepo.findByCustIdAndStatus("C1001", STATUS_PENDING))
                .thenReturn(List.of(pending));

        Optional<RateRequest> result = service.findPendingCustomerRateRequest("C1001");

        assertTrue(result.isPresent());
        assertEquals(1, result.get().getId());
    }

    @Test
    void findPendingCustomerRateRequest_noneFound_returnsEmpty() {
        when(rateRequestRepo.findByCustIdAndStatus("C1001", STATUS_PENDING))
                .thenReturn(List.of());

        Optional<RateRequest> result = service.findPendingCustomerRateRequest("C1001");

        assertFalse(result.isPresent());
    }

    @Test
    void findPendingCustomerRateAccept_returnsFirstApproved() {
        RateRequest approved = new RateRequest();
        approved.setId(2);
        when(rateRequestRepo.findByCustIdAndStatus("C1001", STATUS_APPROVED))
                .thenReturn(List.of(approved));

        Optional<RateRequest> result = service.findPendingCustomerRateAccept("C1001");

        assertTrue(result.isPresent());
        assertEquals(2, result.get().getId());
    }
}
