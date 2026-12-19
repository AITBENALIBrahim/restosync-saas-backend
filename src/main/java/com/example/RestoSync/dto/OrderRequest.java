package com.example.RestoSync.dto;

import java.util.List;

public record OrderRequest(
        String orderType,
        Integer tableNumber,
        List<OrderItemRequest> items
) {}