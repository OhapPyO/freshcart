package com.freshcart.warehouse_service.data.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductLowStockEvent {
    private long productId;
    private String name;
    private int stockLeft;

    public ProductLowStockEvent() {
    }

    public ProductLowStockEvent(long productId, String name, int stockLeft) {
        this.productId = productId;
        this.name = name;
        this.stockLeft = stockLeft;
    }
}
