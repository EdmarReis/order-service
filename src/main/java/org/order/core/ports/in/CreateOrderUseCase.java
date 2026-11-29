package org.order.core.ports.in;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.order.core.domain.Order;
import org.order.core.domain.OrderItem;

import java.util.List;
import java.util.UUID;

public interface CreateOrderUseCase {
    Order createOrder(UUID customerId, List<OrderItem> items);
}
