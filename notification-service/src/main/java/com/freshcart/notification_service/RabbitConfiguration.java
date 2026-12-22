package com.freshcart.notification_service;


import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfiguration {

    @Bean
    public Binding emailBinding() {
        return BindingBuilder
                .bind(emailQueue())
                .to(notifyExchange())
                .with("email");
    }

    @Bean
    public Binding smsBinding() {
        return BindingBuilder
                .bind(smsQueue())
                .to(notifyExchange())
                .with("sms");
    }


    @Bean
    public Queue hello() {
        return new Queue("hello");
    }

    @Bean
    public DirectExchange notifyExchange() {
        return new DirectExchange("notify");
    }

    @Bean()
    public Queue emailQueue() {
        return new Queue("notify.email");
    }

    @Bean()
    public Queue smsQueue() {
        return new Queue("notify.sms");
    }


}
