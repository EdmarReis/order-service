package org.order.core.ports.out;

import org.order.core.domain.Order;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface SaveOrderPort {
    Optional<Order> findById(UUID id);
    Order save(Order order);
    int updateStatus(UUID orderId, String status);
    int updateStatusBatch(Collection<UUID> orderIds, String status);
}