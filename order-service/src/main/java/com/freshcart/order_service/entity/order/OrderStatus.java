package com.freshcart.order_service.entity.order;

import java.util.Map;

public enum OrderStatus {
    ORDER_APPROVED,
    PACKED,
    ON_THE_WAY,
    CANCELLED,
    DELIVERED;

    private static final Map<OrderStatus, OrderStatus> ALLOWED_TRANSITIONS =
            Map.of(
                    ORDER_APPROVED, PACKED,
                    PACKED, ON_THE_WAY,
                    ON_THE_WAY, DELIVERED
            );

    public boolean canTransitionTo(OrderStatus nextStatus) {
        return ALLOWED_TRANSITIONS.get(this) == nextStatus;
    }

    public OrderStatus transitionTo(OrderStatus nextStatus) {
        if (!canTransitionTo(nextStatus)) {
            throw new IllegalStateException(
                    "Invalid order status transition: " + this + " -> " + nextStatus
            );
        }

        return nextStatus;
    }
}