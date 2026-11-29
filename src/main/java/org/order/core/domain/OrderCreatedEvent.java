package org.order.core.domain;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

// Records são ideais para Eventos porque são imutáveis
public record OrderCreatedEvent(
        UUID orderId,
        UUID customerId,
        LocalDateTime createdAt,
        List<OrderItem> items
) {}
