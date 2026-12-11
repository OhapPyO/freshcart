package com.freshcart.warehouse_service.listener;

import com.freshcart.warehouse_service.data.response.OrderPlacedEvent;
import com.freshcart.warehouse_service.service.PickingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;


@Slf4j
@Component
@RequiredArgsConstructor
public class OrderPlacedListener {

    private final PickingService pickingService;


    @KafkaListener(topics = "order-placed", properties = "spring.json.value.default.type=com.freshcart.warehouse_service.data.response.OrderPlacedEvent")
    public void orderPlaced(OrderPlacedEvent orderPlacedEvent) {
        log.info("OrderPlacedEvent received: {}", orderPlacedEvent );
        pickingService.createPickingList(orderPlacedEvent);
    }

}
