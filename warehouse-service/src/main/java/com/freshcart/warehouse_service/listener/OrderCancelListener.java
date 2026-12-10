package com.freshcart.warehouse_service.listener;

import com.freshcart.warehouse_service.data.response.OrderCancelledEvent;
import com.freshcart.warehouse_service.service.PickingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;


@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCancelListener {

    private final PickingService pickingService;


    @KafkaListener(topics = "order-cancelled",properties = "spring.json.value.default.type=com.freshcart.warehouse_service.data.response.OrderCancelledEvent")
    public void orderCancelled(OrderCancelledEvent orderCancelledEvent) {
        log.info("OrderCancelledEvent received: {}", orderCancelledEvent );
        pickingService.cancelPickingList(orderCancelledEvent);
    }

}
