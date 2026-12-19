package com.freshcart.notification_service.listener;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class HelloListener {

    @RabbitListener(queues = "hello")
    public void onMessage(String text) {
        log.info("Received: {}", text);
    }
}
