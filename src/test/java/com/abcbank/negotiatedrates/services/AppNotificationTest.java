package com.abcbank.negotiatedrates.services;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.abcbank.negotiatedrates.config.AppConfigProperties;
import com.abcbank.negotiatedrates.entities.RateRequest;
import com.abcbank.negotiatedrates.utils.Emailer;

@ExtendWith(MockitoExtension.class)
class AppNotificationTest {

    @Mock
    private Emailer emailer;

    @Mock
    private AppConfigProperties appConfigProperties;

    @InjectMocks
    private AppNotification appNotification;

    private RateRequest request;

    @BeforeEach
    void setUp() {
        org.mockito.Mockito.when(appConfigProperties.getEmailFrom()).thenReturn("helpdesk@abcthebank.com");
        request = new RateRequest();
        request.setRequestedBy("jane doe");
        request.setCustomerName("Acme Ltd");
        request.setSourceCurrency("KES");
        request.setDestinationCurrency("USD");
        request.setGrantedRate(1.05);
        request.setGrantedAmountLimit(1000.0);
        request.setNotificationEmail("cust@example.com");
    }

    @Test
    void send_granted_sendsOnceWithGrantedSubject() {
        appNotification.sendRateRequestNotification(request, "granted");

        ArgumentCaptor<String> subjectCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> toCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailer, times(1)).send(any(), toCaptor.capture(), subjectCaptor.capture(), any());
        org.junit.jupiter.api.Assertions.assertEquals("Negotiated Rate Request Granted", subjectCaptor.getValue());
        org.junit.jupiter.api.Assertions.assertEquals("cust@example.com", toCaptor.getValue());
    }

    @Test
    void send_accepted_sendsOnceWithAcceptedSubject() {
        request.setGrantedAmountLimit(1000.0);
        request.setGrantedRate(1.05);

        appNotification.sendRateRequestNotification(request, "accepted");

        ArgumentCaptor<String> subjectCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailer, times(1)).send(any(), any(), subjectCaptor.capture(), bodyCaptor.capture());
        org.junit.jupiter.api.Assertions.assertEquals("Negotiated Rate Offer Accepted", subjectCaptor.getValue());
        org.junit.jupiter.api.Assertions.assertTrue(bodyCaptor.getValue().contains("upto 1,000.00 with this rate"));
    }

    @Test
    void send_rejected_sendsOnceWithRejectedSubject() {
        appNotification.sendRateRequestNotification(request, "rejected");

        ArgumentCaptor<String> subjectCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailer, times(1)).send(any(), any(), subjectCaptor.capture(), any());
        org.junit.jupiter.api.Assertions.assertEquals("Negotiated Rate Offer Rejected", subjectCaptor.getValue());
    }

    @Test
    void send_default_sendsTreasuryAndCustomer() {
        appNotification.sendRateRequestNotification(request, "initiated");

        ArgumentCaptor<String> toCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailer, times(2)).send(any(), toCaptor.capture(), any(), any());
        org.junit.jupiter.api.Assertions.assertEquals("treasury@abcthebank.com", toCaptor.getAllValues().get(0));
        org.junit.jupiter.api.Assertions.assertEquals("cust@example.com", toCaptor.getAllValues().get(1));
    }

    @Test
    void send_typeCaseInsensitive() {
        appNotification.sendRateRequestNotification(request, "GRANTED");

        ArgumentCaptor<String> subjectCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailer, times(1)).send(any(), any(), subjectCaptor.capture(), any());
        org.junit.jupiter.api.Assertions.assertEquals("Negotiated Rate Request Granted", subjectCaptor.getValue());
    }
}
