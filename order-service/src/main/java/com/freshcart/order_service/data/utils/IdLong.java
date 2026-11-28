package com.freshcart.order_service.data.utils;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IdLong {
    private long id;
    private long value;

    public IdLong() {
    }

    public IdLong(long id, long value) {
        this.id = id;
        this.value = value;
    }


}
