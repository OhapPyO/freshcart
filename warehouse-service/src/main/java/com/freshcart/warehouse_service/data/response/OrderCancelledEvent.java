package com.freshcart.warehouse_service.data.response;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class OrderCancelledEvent {
    private long id;
    public OrderCancelledEvent() {
    }

    public OrderCancelledEvent(long id) {
        this.id = id;
    }
}
