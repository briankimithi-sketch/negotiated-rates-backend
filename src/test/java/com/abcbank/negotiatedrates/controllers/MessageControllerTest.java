package com.abcbank.negotiatedrates.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.abcbank.negotiatedrates.producer.RabbitMQProducer;

@ExtendWith(MockitoExtension.class)
class MessageControllerTest {

    @Mock
    private RabbitMQProducer producer;

    @InjectMocks
    private MessageController controller;

    @Test
    void sendMessage_delegatesToProducerAndReturnsConfirmation() {
        String result = controller.sendMessage("hello");

        verify(producer).sendMessage("hello");
        assertEquals("Message sent: hello", result);
    }
}
