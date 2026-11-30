package org.order.core.usecase;

import org.order.core.ports.out.SaveOrderPort;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class CompleteOrderUseCase {

    private final SaveOrderPort orderRepository;

    public CompleteOrderUseCase(SaveOrderPort orderRepository) {
        this.orderRepository = orderRepository;
    }

    public void execute(UUID orderId) {
        executeBatch(List.of(orderId));
    }

    public void executeBatch(List<UUID> orderIds) {
        Set<UUID> uniqueIds = new LinkedHashSet<>(orderIds);
        if (uniqueIds.isEmpty()) {
            return;
        }
        orderRepository.updateStatusBatch(uniqueIds, "COMPLETED");
    }
}