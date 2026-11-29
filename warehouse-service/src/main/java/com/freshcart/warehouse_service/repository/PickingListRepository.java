package com.freshcart.warehouse_service.repository;


import com.freshcart.warehouse_service.entity.picking.PickingListEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PickingListRepository extends JpaRepository<PickingListEntity,Long> {

     PickingListEntity findFirstByIdAndDeletedIsFalse(long id);
     boolean existsByOrderIdAndDeletedIsFalse(long orderId);
     List<PickingListEntity> findAllByDeletedIsFalse();
     List<PickingListEntity> findAllBySlotIdAndDeletedIsFalse(long slotId);
}
