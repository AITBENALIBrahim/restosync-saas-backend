package com.example.RestoSync.event;

import java.util.List;

public record OrderPaidEvent(
        Long orderId,
        String branchCode,
        List<OrderItemDto> items
) {}
