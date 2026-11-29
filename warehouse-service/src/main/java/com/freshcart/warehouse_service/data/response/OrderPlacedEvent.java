package com.freshcart.warehouse_service.data.response;

import com.freshcart.warehouse_service.data.utils.IdLong;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
public class OrderPlacedEvent {
    private long id;
    private long slot;
    //ProductId,quantity
    private List<IdLong> orderItems;
    public OrderPlacedEvent() {
    }

    public OrderPlacedEvent(long id, long slot, List<IdLong> orderItems) {
        this.id = id;
        this.slot = slot;
        this.orderItems = orderItems;
    }
}
