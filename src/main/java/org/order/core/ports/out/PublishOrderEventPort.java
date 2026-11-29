package org.order.core.ports.out;

import org.order.core.domain.OrderCreatedEvent;

import java.util.List;

public interface PublishOrderEventPort {
    void publish(OrderCreatedEvent event);
    //void publishAll(List<OrderCreatedEvent> events);
}