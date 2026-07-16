package com.abcbank.negotiatedrates.services;

import java.sql.Timestamp;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.abcbank.negotiatedrates.dto.DTOTransfer;
import com.abcbank.negotiatedrates.entities.RateRequest;
import com.abcbank.negotiatedrates.entities.Transfer;
import com.abcbank.negotiatedrates.repo.RateRequestRepo;
import com.abcbank.negotiatedrates.repo.TransferRepo;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class TransferService {

    private final RateRequestRepo rateRequestRepo;
    private final TransferRepo transferRepo;

    public TransferService(RateRequestRepo rateRequestRepo, TransferRepo transferRepo) {
        this.rateRequestRepo = rateRequestRepo;
        this.transferRepo = transferRepo;
    }

    public Transfer saveTransfer(DTOTransfer dtoTransfer) {
        Transfer transfer;

        // If updating an existing transfer
        if (dtoTransfer.getId() != null && dtoTransfer.getId() > 0) {
            transfer = transferRepo.findById(dtoTransfer.getId()).orElse(null);
        } else {
            transfer = new Transfer();
        }

        transfer = mapEntity(dtoTransfer, transfer);

        Timestamp ts = new Timestamp(System.currentTimeMillis());
        transfer.setEdittedOn(ts);
        if (transfer.getCreatedOn() == null) {
            transfer.setCreatedOn(ts);
        }

        try {
            transfer = transferRepo.save(transfer);
            return transfer;
        } catch (Exception e) {
            log.error("Error saving transfer: {}", e.getMessage(), e);
        }
        return null;
    }

    private Transfer mapEntity(DTOTransfer dtoTransfer, Transfer transfer) {
        log.info("Mapping DTOTransfer to Transfer entity: {}", dtoTransfer);

        RateRequest rateRequest = null;
        if (dtoTransfer.getRateRequestId() != null) {
            rateRequest = rateRequestRepo.findById(dtoTransfer.getRateRequestId()).orElse(null);
        }

        if (dtoTransfer.getId() != null) {
            transfer.setId(dtoTransfer.getId());
        }
        transfer.setAmount(dtoTransfer.getAmount());
        transfer.setCreatedBy(dtoTransfer.getCreatedBy());
        transfer.setRecipientName(dtoTransfer.getRecipientName());
        transfer.setRecipientAddress(dtoTransfer.getRecipientAddress());
        transfer.setRecipientBank(dtoTransfer.getRecipientBank());
        transfer.setRecipientBankAddress(dtoTransfer.getRecipientBankAddress());
        transfer.setSourceAccount(dtoTransfer.getSourceAccount());
        transfer.setSourceCurrency(dtoTransfer.getSourceCurrency());
        transfer.setDestinationCurrency(dtoTransfer.getDestinationCurrency());
        transfer.setRateRequest(rateRequest);

        return transfer;
    }

    public TransferRepo getTransferRepo() {
        return transferRepo;
    }
}
