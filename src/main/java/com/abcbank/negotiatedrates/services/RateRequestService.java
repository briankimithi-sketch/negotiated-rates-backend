package com.abcbank.negotiatedrates.services;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.abcbank.negotiatedrates.dto.DTORateApproval;
import com.abcbank.negotiatedrates.dto.DTORateRequest;
import com.abcbank.negotiatedrates.entities.RateRequest;
import com.abcbank.negotiatedrates.repo.RateRequestRepo;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class RateRequestService {

    @Autowired
    private RateRequestRepo rateRequestRepo;

    public RateRequest saveRateRequest(DTORateRequest dtoRateRequest) {
        RateRequest rateRequest = new RateRequest();

        if (dtoRateRequest.getId() > 0) {
            rateRequest = rateRequestRepo.findById(dtoRateRequest.getId());
            if (rateRequest == null || rateRequest.getUuid() == null) return new RateRequest();
            if (!rateRequest.getUuid().equals(dtoRateRequest.getUuid())) return new RateRequest();
        } else {
            UUID uuid = UUID.randomUUID();
            rateRequest.setUuid(uuid.toString());
            rateRequest.setStatus((byte) 0);
        }

        rateRequest = mapEntity(dtoRateRequest, rateRequest);

        if (rateRequest.getCustId() == null ||
            rateRequest.getSourceCurrency() == null ||
            rateRequest.getDestinationCurrency() == null ||
            rateRequest.getRequestedAmountLimit() < 0.1) {
            return new RateRequest();
        }

        Timestamp ts = new Timestamp(System.currentTimeMillis());
        rateRequest.setEdittedOn(ts);
        if (rateRequest.getCreatedOn() == null) {
            rateRequest.setCreatedOn(ts);
        }

        try {
            log.info("Persisting RateRequest: {}", rateRequest);
            return rateRequestRepo.save(rateRequest);
        } catch (Exception e) {
            log.error("Error saving RateRequest: {}", e.getMessage(), e);
            return new RateRequest();
        }
    }

    public RateRequest saveRateApproval(DTORateApproval dtoRateApproval) {
        if (dtoRateApproval.getId() <= 0) return new RateRequest();

        RateRequest rateRequest = rateRequestRepo.findById(dtoRateApproval.getId());
        if (rateRequest == null || rateRequest.getUuid() == null) return new RateRequest();
        if (!rateRequest.getUuid().equals(dtoRateApproval.getUuid())) return new RateRequest();

        rateRequest.setGrantedAmountLimit(dtoRateApproval.getGrantedAmountLimit());
        rateRequest.setGrantedRate(dtoRateApproval.getGrantedRate());
        rateRequest.setGrantedBy(dtoRateApproval.getGrantedBy());
        rateRequest.setStatus(dtoRateApproval.getStatus());

        Timestamp ts = new Timestamp(System.currentTimeMillis());
        rateRequest.setEdittedOn(ts);

        try {
            return rateRequestRepo.save(rateRequest);
        } catch (Exception e) {
            log.error("Error approving RateRequest: {}", e.getMessage(), e);
            return new RateRequest();
        }
    }

    private RateRequest mapEntity(DTORateRequest dtoRateRequest, RateRequest request) {
        request.setId(dtoRateRequest.getId());
        request.setRequestedAmountLimit(dtoRateRequest.getAmountLimit());
        request.setCustId(dtoRateRequest.getCustId());
        request.setRequestedBy(dtoRateRequest.getRequestedBy());
        request.setRequestedRate(dtoRateRequest.getRequestedRate());
        request.setCustomerName(dtoRateRequest.getCustomerName());
        request.setSourceCurrency(dtoRateRequest.getSourceCurrency());
        request.setDestinationCurrency(dtoRateRequest.getDestinationCurrency());
        request.setTransferType(dtoRateRequest.getTransferType());
        request.setNotificationEmail(dtoRateRequest.getNotificationEmail());
        return request;
    }

    public RateRequest findPendingCustomerRateRequest(String custId) {
        byte pendingTreasuryStatus = 0;
        List<RateRequest> rateRequests = rateRequestRepo.findByCustIdAndStatus(custId, pendingTreasuryStatus);
        return rateRequests.isEmpty() ? new RateRequest() : rateRequests.get(0);
    }

    public RateRequest findPendingCustomerRateAccept(String custId) {
        byte pendingCustomerStatus = 1;
        List<RateRequest> rateRequests = rateRequestRepo.findByCustIdAndStatus(custId, pendingCustomerStatus);
        return rateRequests.isEmpty() ? new RateRequest() : rateRequests.get(0);
    }

    public RateRequest findPendingCustomerRateAcceptByCustId(String custId) {
        return findPendingCustomerRateAccept(custId);
    }

    public RateRequestRepo getRateRequestRepo() {
        return rateRequestRepo;
    }
}
