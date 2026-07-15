package com.abcbank.negotiatedrates.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

class RabbitMQConfigTest {

    private final RabbitMQConfig config = new RabbitMQConfig();

    @Test
    void exchange_hasConfiguredName() {
        DirectExchange exchange = config.exchange();
        assertEquals(RabbitMQConfig.EXCHANGE_NAME, exchange.getName());
    }

    @Test
    void queue_isDurableWithConfiguredName() {
        Queue queue = config.queue();
        assertEquals(RabbitMQConfig.QUEUE_NAME, queue.getName());
        assertTrue(queue.isDurable());
    }

    @Test
    void binding_linksQueueToExchangeWithRoutingKey() {
        Queue queue = config.queue();
        DirectExchange exchange = config.exchange();
        Binding binding = config.binding(queue, exchange);

        assertEquals(RabbitMQConfig.QUEUE_NAME, binding.getDestination());
        assertEquals(RabbitMQConfig.EXCHANGE_NAME, binding.getExchange());
        assertEquals(RabbitMQConfig.ROUTING_KEY, binding.getRoutingKey());
    }

    @Test
    void rabbitTemplate_isCreated() {
        ConnectionFactory connectionFactory = Mockito.mock(ConnectionFactory.class);
        RabbitTemplate template = config.rabbitTemplate(connectionFactory);
        assertNotNull(template);
    }
}
