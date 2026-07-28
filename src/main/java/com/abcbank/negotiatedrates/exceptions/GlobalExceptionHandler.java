package com.abcbank.negotiatedrates.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidNegotiatedRateRequestException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequest(InvalidNegotiatedRateRequestException ex) {
        return new ResponseEntity<>(
            new ErrorResponse(LocalDateTime.now(), ex.getMessage(), "Invalid Negotiated Rate Request"),
            HttpStatus.BAD_REQUEST
        );
    }

    @ExceptionHandler(NegotiatedRateGrantException.class)
    public ResponseEntity<ErrorResponse> handleGrant(NegotiatedRateGrantException ex) {
        return new ResponseEntity<>(
            new ErrorResponse(LocalDateTime.now(), ex.getMessage(), "Negotiated Rate Grant Error"),
            HttpStatus.CONFLICT
        );
    }

    @ExceptionHandler(NegotiatedRateAcceptanceException.class)
    public ResponseEntity<ErrorResponse> handleAcceptance(NegotiatedRateAcceptanceException ex) {
        return new ResponseEntity<>(
            new ErrorResponse(LocalDateTime.now(), ex.getMessage(), "Negotiated Rate Acceptance Error"),
            HttpStatus.NOT_FOUND
        );
    }

    @ExceptionHandler(NegotiatedRateTransferException.class)
    public ResponseEntity<ErrorResponse> handleTransfer(NegotiatedRateTransferException ex) {
        return new ResponseEntity<>(
            new ErrorResponse(LocalDateTime.now(), ex.getMessage(), "Negotiated Rate Transfer Error"),
            HttpStatus.INTERNAL_SERVER_ERROR
        );
    }

    @ExceptionHandler(NegotiatedRatesException.class)
    public ResponseEntity<ErrorResponse> handleGenericNegotiatedRate(NegotiatedRatesException ex) {
        return new ResponseEntity<>(
            new ErrorResponse(LocalDateTime.now(), ex.getMessage(), "Negotiated Rates Error"),
            HttpStatus.BAD_REQUEST
        );
    }
}
