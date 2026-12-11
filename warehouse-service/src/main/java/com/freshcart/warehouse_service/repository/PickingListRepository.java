package com.freshcart.warehouse_service.repository;


import com.freshcart.warehouse_service.entity.picking.PickStatus;
import com.freshcart.warehouse_service.entity.picking.PickingListEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PickingListRepository extends JpaRepository<PickingListEntity,Long> {

     boolean existsByOrderIdAndDeletedIsFalse(long orderId);
     PickingListEntity findFirstByOrderIdAndDeletedIsFalse(long orderId);
     List<PickingListEntity> findAllBySlotIdAndDeletedIsFalse(long slotId);
}
