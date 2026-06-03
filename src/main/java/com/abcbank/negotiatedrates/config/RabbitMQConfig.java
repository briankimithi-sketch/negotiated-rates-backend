package com.abcbank.negotiatedrates.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Constants for exchange, queue, and routing key
    public static final String EXCHANGE_NAME = "exchange-name";
    public static final String QUEUE_NAME = "queue-name";
    public static final String ROUTING_KEY = "routing-key";

    // Declare a Direct Exchange
    @Bean
    public DirectExchange exchange() {
        return new DirectExchange(EXCHANGE_NAME);
    }

    // Declare a durable Queue (true = survives broker restart)
    @Bean
    public Queue queue() {
        return new Queue(QUEUE_NAME, true);
    }

    // Bind the Queue to the Exchange with the routing key
    @Bean
    public Binding binding(Queue queue, DirectExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with(ROUTING_KEY);
    }

    // Declare RabbitTemplate bean so it can be autowired
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        return new RabbitTemplate(connectionFactory);
    }
}
