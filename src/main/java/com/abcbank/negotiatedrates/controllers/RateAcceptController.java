package com.abcbank.negotiatedrates.controllers;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

    @GetMapping("/{custId}")
    public ResponseEntity<RateRequest> getPendingAccept(@PathVariable String custId) {
        Optional<RateRequest> pending = rateRequestService.findPendingCustomerRateAccept(custId);
        return pending.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> acceptOrReject(@RequestBody DTORateAccept dto) {
        Optional<RateRequest> updated = rateRequestService.saveRateAccept(dto);
        return updated.<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @PostMapping("/{custId}/{action}")
    public ResponseEntity<?> acceptOrRejectByPath(@PathVariable String custId, @PathVariable String action) {
        Optional<RateRequest> pending = rateRequestService.findPendingCustomerRateAccept(custId);

        if (pending.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        RateRequest entity = pending.get();
        DTORateAccept dto = new DTORateAccept();
        dto.setId(entity.getId());
        dto.setUuid(entity.getUuid());
        dto.setCustId(custId);
        dto.setAction(action);

        Optional<RateRequest> updated = rateRequestService.saveRateAccept(dto);
        return updated.<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @PostMapping("/{custId}/transfer")
    public ResponseEntity<?> postTransfer(@PathVariable String custId, @RequestBody DTOTransfer dto) {
        Optional<RateRequest> pending = rateRequestService.findPendingCustomerRateAccept(custId);

        if (pending.isEmpty()) {
            return ResponseEntity.badRequest().body(new DTOResponse("400", "No approved rate request found for customer", true));
        }

        RateRequest rateRequest = pending.get();
        dto.setRateRequestId(rateRequest.getId());
        dto.setCustId(custId);

        Transfer saved = transferService.saveTransfer(dto);
        if (saved == null || saved.getId() == 0) {
            return ResponseEntity.badRequest().body(new DTOResponse("500", "Unable to save transfer", true));
        }

        return ResponseEntity.ok(saved);
    }
}
