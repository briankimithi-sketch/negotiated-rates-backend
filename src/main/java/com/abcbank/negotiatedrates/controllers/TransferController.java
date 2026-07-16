package com.abcbank.negotiatedrates.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.abcbank.negotiatedrates.dto.DTOTransfer;
import com.abcbank.negotiatedrates.dto.DTOResponse;
import com.abcbank.negotiatedrates.entities.Transfer;
import com.abcbank.negotiatedrates.services.TransferService;

@RestController
@RequestMapping("/negotiated-rates/api")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping("/transfer-posting")
    public ResponseEntity<?> postTransfer(@RequestBody DTOTransfer dto) {
        if (dto.getRateRequestId() == null || dto.getRateRequestId() <= 0) {
            return ResponseEntity.badRequest().body(new DTOResponse("400", "rateRequestId is required and must be greater than 0", true));
        }
        if (dto.getAmount() == null || dto.getAmount() <= 0) {
            return ResponseEntity.badRequest().body(new DTOResponse("400", "amount is required and must be greater than 0", true));
        }
        if (dto.getSourceCurrency() == null || dto.getSourceCurrency().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(new DTOResponse("400", "sourceCurrency is required", true));
        }
        if (dto.getDestinationCurrency() == null || dto.getDestinationCurrency().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(new DTOResponse("400", "destinationCurrency is required", true));
        }
        if (dto.getCreatedBy() == null || dto.getCreatedBy().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(new DTOResponse("400", "createdBy is required", true));
        }

        Transfer saved = transferService.saveTransfer(dto);
        if (saved == null || saved.getId() == 0) {
            return ResponseEntity.badRequest().body(new DTOResponse("500", "Unable to save transfer", true));
        }
        return ResponseEntity.ok(saved);
    }
}
