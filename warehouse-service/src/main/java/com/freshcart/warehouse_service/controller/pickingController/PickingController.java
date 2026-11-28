package com.freshcart.warehouse_service.controller.pickingController;


import com.freshcart.warehouse_service.data.response.PickingResponse;
import com.freshcart.warehouse_service.service.PickingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/picking")
public class PickingController {

    @Autowired
    private PickingService pickingService;

        @GetMapping("/{slotId}")
    public List<PickingResponse> pickingList(
            @PathVariable long slotId
    ) {
            return pickingService.getPickingList(slotId);
    }




}
