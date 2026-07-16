package com.abcbank.negotiatedrates.controllers;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.abcbank.negotiatedrates.dto.DTORateAccept;
import com.abcbank.negotiatedrates.dto.DTORateApproval;
import com.abcbank.negotiatedrates.dto.DTORateRequest;
import com.abcbank.negotiatedrates.dto.DTOResponse;
import com.abcbank.negotiatedrates.entities.RateRequest;
import com.abcbank.negotiatedrates.exceptions.BadRequestException;
import com.abcbank.negotiatedrates.services.RateRequestService;

@RestController
@RequestMapping("/negotiated-rates/api/rate-requests")
public class RateRequestController {

    private final RateRequestService rateRequestService;

    public RateRequestController(RateRequestService rateRequestService) {
        this.rateRequestService = rateRequestService;
    }

    @PostMapping
    public ResponseEntity<?> createRateRequest(@RequestBody DTORateRequest dto) {
        try {
            Optional<RateRequest> saved = rateRequestService.saveRateRequest(dto);
            return saved.<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.badRequest()
                            .body(new DTOResponse("500", "Unable to save rate request", true)));
        } catch (BadRequestException e) {
            return ResponseEntity.badRequest().body(new DTOResponse("400", e.getMessage(), true));
        }
    }

    @PostMapping("/rate-accepting")
    public ResponseEntity<?> acceptRateRequest(@RequestBody DTORateAccept dto) {
        Optional<RateRequest> saved = rateRequestService.saveRateAccept(dto);
        return saved.<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.badRequest()
                        .body(new DTOResponse("400", "Invalid, unknown, or not-yet-approved rate request", true)));
    }

    @PostMapping("/approval")
    public ResponseEntity<?> approveRateRequest(@RequestBody DTORateApproval dto) {
        Optional<RateRequest> saved = rateRequestService.saveRateApproval(dto);
        return saved.<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.badRequest()
                        .body(new DTOResponse("400", "Invalid or unknown rate request approval", true)));
    }
}
