package com.abcbank.negotiatedrates.services;

import java.sql.Timestamp;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.abcbank.negotiatedrates.dto.DTORateAccept;
import com.abcbank.negotiatedrates.dto.DTORateApproval;
import com.abcbank.negotiatedrates.dto.DTORateRequest;
import com.abcbank.negotiatedrates.entities.RateRequest;
import com.abcbank.negotiatedrates.repo.RateRequestRepo;
import com.abcbank.negotiatedrates.exceptions.InvalidNegotiatedRateRequestException;
import com.abcbank.negotiatedrates.exceptions.NegotiatedRateGrantException;
import com.abcbank.negotiatedrates.exceptions.NegotiatedRateAcceptanceException;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class RateRequestService {

    private static final byte STATUS_PENDING = 0;
    private static final byte STATUS_APPROVED = 1;
    private static final byte STATUS_ACCEPTED = 2;

    private final RateRequestRepo rateRequestRepo;

    public RateRequestService(RateRequestRepo rateRequestRepo) {
        this.rateRequestRepo = rateRequestRepo;
    }

    
    
    
    public RateRequest saveRateRequest(DTORateRequest dto) {
        RateRequest entity = prepareEntity(dto);

        if (!isValid(entity)) {
            String reason = validationFailureReason(entity);
            log.warn("Invalid RateRequest payload: {} - {}", dto, reason);
            throw new InvalidNegotiatedRateRequestException(reason);
        }

        applyTimestamps(entity);

        try {
            log.info("Saving RateRequest: {}", entity);
            return rateRequestRepo.save(entity);
        } catch (Exception e) {
            log.error("Error saving RateRequest", e);
            throw new NegotiatedRateGrantException("Database error while saving RateRequest");
        }
    }

 
    

    public RateRequest saveRateAccept(DTORateAccept dto) {
        if (dto.getId() == null || dto.getId() <= 0 || dto.getUuid() == null || dto.getAction() == null) {
            throw new InvalidNegotiatedRateRequestException("Invalid accept payload");
        }

        RateRequest entity = rateRequestRepo.findById(dto.getId())
                .orElseThrow(() -> new NegotiatedRateAcceptanceException("RateRequest not found"));

        if (!isEntityValid(entity, dto.getUuid())) {
            throw new NegotiatedRateAcceptanceException("Invalid UUID for RateRequest");
        }

        if (entity.getStatus() != STATUS_APPROVED) {
            throw new NegotiatedRateAcceptanceException("RateRequest is not approved yet");
        }

        String action = dto.getAction().toUpperCase();
        switch (action) {
            case "ACCEPT":
                entity.setStatus(STATUS_ACCEPTED);
                break;
            case "REJECT":
                entity.setStatus(STATUS_PENDING);
                break;
            default:
                throw new InvalidNegotiatedRateRequestException("Invalid action: " + action);
        }

        applyTimestamps(entity);

        try {
            return rateRequestRepo.save(entity);
        } catch (Exception e) {
            log.error("Error {} RateRequest", action.toLowerCase(), e);
            throw new NegotiatedRateAcceptanceException("Database error while " + action.toLowerCase() + " RateRequest");
        }
    }

    
    
    
    public RateRequest saveRateApproval(DTORateApproval dto) {
        if (dto.getId() == null || dto.getId() <= 0) {
            throw new InvalidNegotiatedRateRequestException("Invalid approval payload");
        }

        RateRequest entity = rateRequestRepo.findById(dto.getId())
                .orElseThrow(() -> new NegotiatedRateGrantException("RateRequest not found"));

        if (!isEntityValid(entity, dto.getUuid())) {
            throw new NegotiatedRateGrantException("Invalid UUID for RateRequest");
        }

        entity.setGrantedAmountLimit(dto.getGrantedAmountLimit());
        entity.setGrantedRate(dto.getGrantedRate());
        entity.setGrantedBy(dto.getGrantedBy());
        entity.setStatus(dto.getStatus());

        applyTimestamps(entity);

        try {
            return rateRequestRepo.save(entity);
        } catch (Exception e) {
            log.error("Error approving RateRequest", e);
            throw new NegotiatedRateGrantException("Database error while approving RateRequest");
        }
    }


 

    public RateRequest findPendingCustomerRateAccept(String custId) {
        return rateRequestRepo.findByCustIdAndStatus(custId, STATUS_APPROVED)
                .stream()
                .findFirst()
                .orElseThrow(() -> new NegotiatedRateAcceptanceException(
                        "No pending accept found for customer " + custId));
    }

    
    

    public void acceptRate(int id) {
        RateRequest entity = rateRequestRepo.findById(id)
                .orElseThrow(() -> new NegotiatedRateAcceptanceException("RateRequest not found"));

        if (entity.getStatus() != STATUS_APPROVED) {
            throw new NegotiatedRateAcceptanceException("RateRequest is not approved yet");
        }

        entity.setStatus(STATUS_ACCEPTED);
        applyTimestamps(entity);

        try {
            rateRequestRepo.save(entity);
        } catch (Exception e) {
            log.error("Error accepting RateRequest", e);
            throw new NegotiatedRateAcceptanceException("Database error while accepting RateRequest");
        }
    }


    
    
    private RateRequest prepareEntity(DTORateRequest dto) {
        if (dto.getId() != null && dto.getId() > 0) {
            RateRequest entity = rateRequestRepo.findById(dto.getId())
                    .orElseThrow(() -> new NegotiatedRateGrantException("RateRequest not found"));

            if (!entity.getUuid().equals(dto.getUuid())) {
                throw new InvalidNegotiatedRateRequestException("Invalid RateRequest update attempt");
            }
            return mapToEntity(dto, entity);
        } else {
            RateRequest entity = new RateRequest();
            entity.setUuid(UUID.randomUUID().toString());
            entity.setStatus(STATUS_PENDING);
            return mapToEntity(dto, entity);
        }
    }

    private RateRequest mapToEntity(DTORateRequest dto, RateRequest entity) {
        if (dto.getId() != null) {
            entity.setId(dto.getId());
        }
        entity.setRequestedAmountLimit(dto.getAmountLimit());
        entity.setCustId(dto.getCustId());
        entity.setRequestedBy(dto.getRequestedBy());
        entity.setRequestedRate(dto.getRequestedRate());
        entity.setCustomerName(dto.getCustomerName());
        entity.setSourceCurrency(dto.getSourceCurrency());
        entity.setDestinationCurrency(dto.getDestinationCurrency());
        entity.setTransferType(dto.getTransferType());
        entity.setNotificationEmail(dto.getNotificationEmail());
        entity.setAppeal(dto.getAppeal() != null && dto.getAppeal());
        return entity;
    }

    private boolean isValid(RateRequest entity) {
        return entity.getCustId() != null
                && entity.getSourceCurrency() != null
                && entity.getDestinationCurrency() != null
                && entity.getRequestedAmountLimit() != null
                && entity.getRequestedAmountLimit() >= 0.1;
    }

    private String validationFailureReason(RateRequest entity) {
        if (entity.getCustId() == null) return "custId is required";
        if (entity.getSourceCurrency() == null) return "sourceCurrency is required";
        if (entity.getDestinationCurrency() == null) return "destinationCurrency is required";
        if (entity.getRequestedAmountLimit() == null) return "amountLimit is required";
        if (entity.getRequestedAmountLimit() < 0.1) return "amountLimit must be at least 0.1";
        return "invalid payload";
    }

    private boolean isEntityValid(RateRequest entity, String uuid) {
        return entity != null && entity.getUuid() != null && entity.getUuid().equals(uuid);
    }

    private void applyTimestamps(RateRequest entity) {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        entity.setEdittedOn(now);
        if (entity.getCreatedOn() == null) {
            entity.setCreatedOn(now);
        }
    }
}
