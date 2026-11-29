package com.freshcart.warehouse_service.entity.picking;

import com.freshcart.warehouse_service.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "picking_list_item")
public class PickingListItemEntity extends BaseEntity {

    private long productId;
    private int quantity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "picking_list_id")
    private PickingListEntity pickingList;

    public PickingListItemEntity() {
    }

    public PickingListItemEntity(long productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }

    public PickingListItemEntity(long productId, int quantity, PickingListEntity pickingList) {
        this.productId = productId;
        this.quantity = quantity;
        this.pickingList = pickingList;
    }
}
