package com.abcbank.negotiatedrates.services;

import java.sql.Timestamp;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.abcbank.negotiatedrates.dto.DTORateAccept;
import com.abcbank.negotiatedrates.dto.DTORateApproval;
import com.abcbank.negotiatedrates.dto.DTORateRequest;
import com.abcbank.negotiatedrates.entities.RateRequest;
import com.abcbank.negotiatedrates.repo.RateRequestRepo;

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

    public Optional<RateRequest> saveRateRequest(DTORateRequest dto) {

        RateRequest entity = prepareEntity(dto);

        if (!isValid(entity)) {
            String reason = validationFailureReason(entity);
            log.warn("Invalid RateRequest payload: {} - {}", dto, reason);
            throw new com.abcbank.negotiatedrates.exceptions.BadRequestException(reason);
        }

        applyTimestamps(entity);

        try {
            log.info("Saving RateRequest: {}", entity);
            return Optional.of(rateRequestRepo.save(entity));
        } catch (Exception e) {
            log.error("Error saving RateRequest", e);
            return Optional.empty();
        }
    }

    public Optional<RateRequest> saveRateAccept(DTORateAccept dto) {

        if (dto.getId() == null || dto.getId() <= 0 || dto.getUuid() == null || dto.getAction() == null) {
            return Optional.empty();
        }

        Optional<RateRequest> optionalEntity = rateRequestRepo.findById(dto.getId());

        if (optionalEntity.isEmpty() || !isEntityValid(optionalEntity.get(), dto.getUuid())) {
            return Optional.empty();
        }

        RateRequest entity = optionalEntity.get();

        if (entity.getStatus() != STATUS_APPROVED) {
            return Optional.empty();
        }

        String action = dto.getAction().toUpperCase();
        if ("ACCEPT".equals(action)) {
            entity.setStatus(STATUS_ACCEPTED);
        } else if ("REJECT".equals(action)) {
            entity.setStatus(STATUS_PENDING);
        } else {
            return Optional.empty();
        }

        applyTimestamps(entity);

        try {
            return Optional.of(rateRequestRepo.save(entity));
        } catch (Exception e) {
            log.error("Error {} RateRequest", action.toLowerCase(), e);
            return Optional.empty();
        }
    }

    public Optional<RateRequest> saveRateApproval(DTORateApproval dto) {

        if (dto.getId() == null || dto.getId() <= 0) {
            return Optional.empty();
        }

        Optional<RateRequest> optionalEntity = rateRequestRepo.findById(dto.getId());

        if (optionalEntity.isEmpty() || !isEntityValid(optionalEntity.get(), dto.getUuid())) {
            return Optional.empty();
        }

        RateRequest entity = optionalEntity.get();

        entity.setGrantedAmountLimit(dto.getGrantedAmountLimit());
        entity.setGrantedRate(dto.getGrantedRate());
        entity.setGrantedBy(dto.getGrantedBy());
        entity.setStatus(dto.getStatus());

        applyTimestamps(entity);

        try {
            return Optional.of(rateRequestRepo.save(entity));
        } catch (Exception e) {
            log.error("Error approving RateRequest", e);
            return Optional.empty();
        }
    }

    private RateRequest prepareEntity(DTORateRequest dto) {

        RateRequest entity = null;

        if (dto.getId() != null && dto.getId() > 0) {
            Optional<RateRequest> optionalEntity = rateRequestRepo.findById(dto.getId());

            if (optionalEntity.isEmpty() || !optionalEntity.get().getUuid().equals(dto.getUuid())) {
                throw new IllegalStateException("Invalid RateRequest update attempt");
            }

            entity = optionalEntity.get();
        } else {
            entity = new RateRequest();
            entity.setUuid(UUID.randomUUID().toString());
            entity.setStatus(STATUS_PENDING);
        }

        return mapToEntity(dto, entity);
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
        if (entity.getCustId() == null) {
            return "custId is required";
        }
        if (entity.getSourceCurrency() == null) {
            return "sourceCurrency is required";
        }
        if (entity.getDestinationCurrency() == null) {
            return "destinationCurrency is required";
        }
        if (entity.getRequestedAmountLimit() == null) {
            return "amountLimit is required";
        }
        if (entity.getRequestedAmountLimit() < 0.1) {
            return "amountLimit must be at least 0.1";
        }
        return "invalid payload";
    }

    private boolean isEntityValid(RateRequest entity, String uuid) {
        return entity != null
                && entity.getUuid() != null
                && entity.getUuid().equals(uuid);
    }

    private void applyTimestamps(RateRequest entity) {
        Timestamp now = new Timestamp(System.currentTimeMillis());

        entity.setEdittedOn(now);

        if (entity.getCreatedOn() == null) {
            entity.setCreatedOn(now);
        }
    }

    public Optional<RateRequest> findPendingCustomerRateRequest(String custId) {
        return rateRequestRepo.findByCustIdAndStatus(custId, STATUS_PENDING)
                .stream()
                .findFirst();
    }

    public Optional<RateRequest> findPendingCustomerRateAccept(String custId) {
        return rateRequestRepo.findByCustIdAndStatus(custId, STATUS_APPROVED)
                .stream()
                .findFirst();
    }
}