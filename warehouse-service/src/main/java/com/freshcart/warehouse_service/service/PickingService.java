package com.freshcart.warehouse_service.service;

import com.freshcart.warehouse_service.data.response.PickingResponse;
import com.freshcart.warehouse_service.repository.PickingListRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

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
}
