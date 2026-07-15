package com.abcbank.negotiatedrates.controllers;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.abcbank.negotiatedrates.dto.DTORateApproval;
import com.abcbank.negotiatedrates.dto.DTORateRequest;
import com.abcbank.negotiatedrates.entities.RateRequest;
import com.abcbank.negotiatedrates.services.RateRequestService;

@RestController
@RequestMapping("/negotiated-rates/api/rate-requests")
public class RateRequestController {

    private final RateRequestService rateRequestService;

    public RateRequestController(RateRequestService rateRequestService) {
        this.rateRequestService = rateRequestService;
    }

    @PostMapping
    public ResponseEntity<RateRequest> createRateRequest(@RequestBody DTORateRequest dto) {
        Optional<RateRequest> saved = rateRequestService.saveRateRequest(dto);
        return saved.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @PostMapping("/approval")
    public ResponseEntity<RateRequest> approveRateRequest(@RequestBody DTORateApproval dto) {
        Optional<RateRequest> saved = rateRequestService.saveRateApproval(dto);
        return saved.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }
}
