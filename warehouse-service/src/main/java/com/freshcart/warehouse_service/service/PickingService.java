package com.freshcart.warehouse_service.service;

import com.freshcart.warehouse_service.data.response.OrderCancelledEvent;
import com.freshcart.warehouse_service.data.response.OrderPlacedEvent;
import com.freshcart.warehouse_service.data.response.PickingResponse;
import com.freshcart.warehouse_service.entity.picking.PickStatus;
import com.freshcart.warehouse_service.entity.picking.PickingListEntity;
import com.freshcart.warehouse_service.entity.picking.PickingListItemEntity;
import com.freshcart.warehouse_service.repository.PickingListRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PickingService {
    private final PickingListRepository pickingListRepository;

    public List<PickingResponse> getPickingList(long slotId) {
        List<PickingResponse> list = slotId == 0 ? null : pickingListRepository.findAllBySlotIdAndDeletedIsFalse(slotId).stream()
                .map(m ->
                        new PickingResponse(m.getId(), m.getOrderId(), m.getSlotId(), m.getStatus().name(), m.getCreationDate())
                )
                .toList();
        if (list == null) {
            return new ArrayList<>();
        }
        return list;
    }

    @Transactional
    public void createPickingList(OrderPlacedEvent event) {
        boolean duplicateOrder = pickingListRepository.existsByOrderIdAndDeletedIsFalse(event.getId());
        if (duplicateOrder) {
            log.info("OrderPlacedEvent already exists for orderId: {}", event.getId());
            return;
        }
        PickingListEntity pickingList = new PickingListEntity(event.getId(), event.getSlot(), PickStatus.TO_PICK);

        List<PickingListItemEntity> pickingListItem = new ArrayList<>();
        event.getOrderItems().forEach(orderItem -> {
            pickingListItem.add(new PickingListItemEntity(orderItem.getId(),
                    (int) orderItem.getValue(),
                    pickingList));

        });
        log.info("OrderPlacedEvent created for orderId: {}", event.getId());

        pickingList.setItems(pickingListItem);
        pickingListRepository.save(pickingList);
        log.info("picking list created for order {} with {} items", event.getId(), pickingListItem.size());
    }

    @Transactional
    public void cancelPickingList(OrderCancelledEvent event) {

        PickingListEntity orderThatMustCancel = pickingListRepository.findFirstByOrderIdAndDeletedIsFalse(event.getId());
        if (orderThatMustCancel == null) {
            log.info("OrderCancelledEvent not found for orderId: {}", event.getId());
            return;
        }
        if (orderThatMustCancel.getStatus() ==  PickStatus.CANCELLED) {
            log.info("OrderCancelledEvent already cancelled: {}", event.getId());
            return;
        }
        orderThatMustCancel.setStatus(PickStatus.CANCELLED);
        log.info("picking list cancelled for order: {}", event.getId());
    }
}
