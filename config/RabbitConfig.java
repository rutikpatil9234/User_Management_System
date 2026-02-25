package com.example.usermanagementsystem.config;

import org.springframework.context.annotation.Bean;
import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Configurable;

@Configurable
public class RabbitConfig {

    @Bean
    public Queue userQueue() {
        return new Queue("user.events", true);
    }
}