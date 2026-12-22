package com.freshcart.notification_service.controller;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    private final RabbitTemplate rabbitTemplate;

    public TestController(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @PostMapping("/hello")
    public String sendHello(@RequestParam String text) {
        rabbitTemplate.convertAndSend("hello", text);
        return "sent";
    }

    @PostMapping("/notify")
    public String sendNotification(@RequestParam String channel, @RequestParam String text) {
        rabbitTemplate.convertAndSend("notify", channel, text);
        return "sent";
    }
}
