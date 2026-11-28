package com.freshcart.warehouse_service.data.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class PickingResponse {
    private long id;
    private long orderId;
    private long slotId;
    private String statusName;
    private LocalDateTime creationDate;

    public PickingResponse() {
    }

    public PickingResponse(long id, long orderId, long slotId, String statusName, LocalDateTime creationDate) {
        this.id = id;
        this.orderId = orderId;
        this.slotId = slotId;
        this.statusName = statusName;
        this.creationDate = creationDate;
    }
}