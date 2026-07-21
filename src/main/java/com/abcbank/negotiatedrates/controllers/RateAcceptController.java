package com.abcbank.negotiatedrates.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.abcbank.negotiatedrates.dto.DTORateAccept;
import com.abcbank.negotiatedrates.dto.DTOTransfer;
import com.abcbank.negotiatedrates.dto.DTOResponse;
import com.abcbank.negotiatedrates.entities.RateRequest;
import com.abcbank.negotiatedrates.entities.Transfer;
import com.abcbank.negotiatedrates.exceptions.InvalidNegotiatedRateRequestException;
import com.abcbank.negotiatedrates.exceptions.NegotiatedRateAcceptanceException;
import com.abcbank.negotiatedrates.services.RateRequestService;
import com.abcbank.negotiatedrates.services.TransferService;

@RestController
@RequestMapping("/negotiated-rates/api/rate-accepting")
public class RateAcceptController {

    private final RateRequestService rateRequestService;
    private final TransferService transferService;

    public RateAcceptController(RateRequestService rateRequestService, TransferService transferService) {
        this.rateRequestService = rateRequestService;
        this.transferService = transferService;
    }

    // ✅ Get pending accept
    @GetMapping("/{custId}")
    public ResponseEntity<RateRequest> getPendingAccept(@PathVariable String custId) {
        try {
            RateRequest pending = rateRequestService.findPendingCustomerRateAccept(custId);
            return ResponseEntity.ok(pending);
        } catch (NegotiatedRateAcceptanceException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    // ✅ Accept or reject via DTO
    @PostMapping
    public ResponseEntity<RateRequest> acceptOrReject(@RequestBody DTORateAccept dto) {
        try {
            RateRequest updated = rateRequestService.saveRateAccept(dto);
            return ResponseEntity.ok(updated);
        } catch (InvalidNegotiatedRateRequestException e) {
            return ResponseEntity.badRequest().build();
        } catch (NegotiatedRateAcceptanceException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    // ✅ Accept or reject via path variables
    @PostMapping("/{custId}/{action}")
    public ResponseEntity<RateRequest> acceptOrRejectByPath(@PathVariable String custId, @PathVariable String action) {
        try {
            RateRequest pending = rateRequestService.findPendingCustomerRateAccept(custId);

            DTORateAccept dto = new DTORateAccept();
            dto.setId(pending.getId());
            dto.setUuid(pending.getUuid());
            dto.setCustId(custId);
            dto.setAction(action);

            RateRequest updated = rateRequestService.saveRateAccept(dto);
            return ResponseEntity.ok(updated);
        } catch (NegotiatedRateAcceptanceException e) {
            return ResponseEntity.badRequest().build();
        } catch (InvalidNegotiatedRateRequestException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // ✅ Post transfer after acceptance
    @PostMapping("/{custId}/transfer")
    public ResponseEntity<?> postTransfer(@PathVariable String custId, @RequestBody DTOTransfer dto) {
        try {
            RateRequest pending = rateRequestService.findPendingCustomerRateAccept(custId);

            dto.setRateRequestId(pending.getId());
            dto.setCustId(custId);

            Transfer saved = transferService.saveTransfer(dto);
            if (saved == null || saved.getId() == 0) {
                return ResponseEntity.badRequest()
                        .body(new DTOResponse("500", "Unable to save transfer", true));
            }
            return ResponseEntity.ok(saved);
        } catch (NegotiatedRateAcceptanceException e) {
            return ResponseEntity.badRequest()
                    .body(new DTOResponse("400", "No approved rate request found for customer", true));
        }
    }
}
