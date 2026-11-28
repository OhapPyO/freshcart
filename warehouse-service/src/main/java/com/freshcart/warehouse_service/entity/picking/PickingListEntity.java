package com.freshcart.warehouse_service.entity.picking;

import com.freshcart.warehouse_service.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@Entity
@Table(name = "picking_list")
public class PickingListEntity extends BaseEntity {

    @Column(unique = true)
    private long orderId;
    private long slotId;

    @Enumerated(EnumType.STRING)
    private PickStatus status;


    @OneToMany(mappedBy = "pickingList", cascade = CascadeType.PERSIST)
    private List<PickingListItemEntity> items;
    public PickingListEntity() {
    }

    public PickingListEntity(long orderId, long slotId, PickStatus status) {
        this.orderId = orderId;
        this.slotId = slotId;
        this.status = status;
    }



}
