package com.freshcart.notification_service.listener;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class NotificationListener {

    @RabbitListener(queues = "hello")
    public void onMessage(String text) {
        log.info("Received: {}", text);
    }
    @RabbitListener(queues = "notify.email")
    public void onMessageEmail(String text) {
        log.info("EMAIL: {}", text);
    }
    @RabbitListener(queues = "notify.sms")
    public void onMessageSms(String text) {
        log.info("SMS: {}", text);
    }
}
