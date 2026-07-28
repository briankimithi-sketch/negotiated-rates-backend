package com.abcbank.negotiatedrates.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.abcbank.negotiatedrates.dto.DTORateAccept;
import com.abcbank.negotiatedrates.dto.DTOTransfer;
import com.abcbank.negotiatedrates.dto.DTOResponse;
import com.abcbank.negotiatedrates.entities.RateRequest;
import com.abcbank.negotiatedrates.entities.Transfer;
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
        RateRequest pending = rateRequestService.findPendingCustomerRateAccept(custId);
        return ResponseEntity.ok(pending);
    }

    // ✅ Accept or reject via DTO
    @PostMapping
    public ResponseEntity<RateRequest> acceptOrReject(@RequestBody DTORateAccept dto) {
        RateRequest updated = rateRequestService.saveRateAccept(dto);
        return ResponseEntity.ok(updated);
    }

    // ✅ Accept or reject via path variables
    @PostMapping("/{custId}/{action}")
    public ResponseEntity<RateRequest> acceptOrRejectByPath(@PathVariable String custId, @PathVariable String action) {
        RateRequest pending = rateRequestService.findPendingCustomerRateAccept(custId);

        DTORateAccept dto = new DTORateAccept();
        dto.setId(pending.getId());
        dto.setUuid(pending.getUuid());
        dto.setCustId(custId);
        dto.setAction(action);

        RateRequest updated = rateRequestService.saveRateAccept(dto);
        return ResponseEntity.ok(updated);
    }

    // ✅ Dedicated accept endpoint
    @PostMapping("/accept/{id}")
    public ResponseEntity<?> acceptRate(@PathVariable int id) {
        // Service throws NegotiatedRateAcceptanceException if not found
        rateRequestService.acceptRate(id);
        return ResponseEntity.ok("Rate accepted successfully");
    }

    // ✅ Post transfer after acceptance
    @PostMapping("/{custId}/transfer")
    public ResponseEntity<?> postTransfer(@PathVariable String custId, @RequestBody DTOTransfer dto) {
        RateRequest pending = rateRequestService.findPendingCustomerRateAccept(custId);

        dto.setRateRequestId(pending.getId());
        dto.setCustId(custId);

        Transfer saved = transferService.saveTransfer(dto);
        if (saved == null || saved.getId() == 0) {
            return ResponseEntity.badRequest()
                    .body(new DTOResponse("500", "Unable to save transfer", true));
        }
        return ResponseEntity.ok(saved);
    }
}
