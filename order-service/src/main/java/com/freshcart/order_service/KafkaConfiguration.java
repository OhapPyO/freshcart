package com.freshcart.order_service;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConfiguration {
     @Bean
    public NewTopic newOrderTopic() {
         return new NewTopic("order-placed", 3, (short) 1);
     }
}
