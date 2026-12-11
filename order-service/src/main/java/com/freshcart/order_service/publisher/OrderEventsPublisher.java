package com.freshcart.order_service.publisher;

import com.freshcart.order_service.data.response.OrderCancelledEvent;
import com.freshcart.order_service.data.response.ProductLowStockEvent;
import com.freshcart.order_service.data.response.OrderPlacedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class OrderEventsPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public OrderEventsPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }


    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publishPlaced(OrderPlacedEvent orderPlacedEvent) {
        kafkaTemplate.send("order-placed", orderPlacedEvent.getId() + "", orderPlacedEvent);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publishCancelled(OrderCancelledEvent orderCancelledEvent) {
        kafkaTemplate.send("order-cancelled", orderCancelledEvent.getId() + "", orderCancelledEvent);
    }


    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publishLowStock(ProductLowStockEvent productLowStockEvent) {
        kafkaTemplate.send("stock-low", productLowStockEvent.getProductId() + "", productLowStockEvent);
    }


}
