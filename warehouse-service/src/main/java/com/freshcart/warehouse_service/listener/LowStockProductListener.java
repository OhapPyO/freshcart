package com.freshcart.warehouse_service.listener;

import com.freshcart.warehouse_service.data.response.ProductLowStockEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;


@Slf4j
@Component
public class LowStockProductListener {

    @KafkaListener(topics = "stock-low", properties = "spring.json.value.default.type=com.freshcart.warehouse_service.data.response.ProductLowStockEvent")
    public void lowStock(ProductLowStockEvent productLowStockEvent) {
        log.warn("LOW STOCK: product {} ({}), {} left", productLowStockEvent.getName(), productLowStockEvent.getProductId(), productLowStockEvent.getStockLeft());
    }

}
