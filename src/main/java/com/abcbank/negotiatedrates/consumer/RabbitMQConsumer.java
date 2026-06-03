package com.abcbank.negotiatedrates.consumer;

import com.abcbank.negotiatedrates.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQConsumer {

    @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
    public void receiveMessage(String message) {
        // Handle the received message here
        System.out.println("Received message: " + message);
    }
}
