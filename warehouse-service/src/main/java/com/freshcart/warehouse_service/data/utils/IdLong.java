package com.freshcart.warehouse_service.data.utils;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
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
