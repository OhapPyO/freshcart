package com.freshcart.order_service.data.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderCancelledEvent {
    private long id;
    public OrderCancelledEvent() {
    }

    public OrderCancelledEvent(long id) {
        this.id = id;
    }
}
