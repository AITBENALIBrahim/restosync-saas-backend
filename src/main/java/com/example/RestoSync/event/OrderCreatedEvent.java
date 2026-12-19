package com.example.RestoSync.event;

import com.example.RestoSync.model.PosOrder;

public record OrderCreatedEvent(PosOrder order) {
}
