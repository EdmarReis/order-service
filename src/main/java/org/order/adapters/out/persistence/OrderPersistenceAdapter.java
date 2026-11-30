package org.order.adapters.out.persistence;

import jakarta.transaction.Transactional;
import org.order.core.domain.Order;
import org.order.core.domain.OrderItem;
import org.order.core.ports.out.SaveOrderPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class OrderPersistenceAdapter implements SaveOrderPort {

    private static final Logger log = LoggerFactory.getLogger(OrderPersistenceAdapter.class);
    private final OrderJpaRepository repository;

    public OrderPersistenceAdapter(OrderJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Order> findById(UUID id) {
        return repository.findByIdWithItems(id).map(entity -> {
            List<OrderItem> domainItems = entity.getItems() != null ? entity.getItems().stream()
                    .map(itemEntity -> new OrderItem(itemEntity.getProductId(), itemEntity.getQuantity()))
                    .toList() : new ArrayList<>();

            return new Order(
                    entity.getId(),
                    entity.getCustomerId(),
                    entity.getStatus(),
                    entity.getCreatedAt(),
                    domainItems
            );
        });
    }

    @Override
    @Transactional
    public int updateStatus(UUID orderId, String status) {
        return repository.updateStatus(orderId, status);
    }

    @Override
    public Order save(Order order) {
        OrderEntity entity = new OrderEntity(
                order.getId(),
                order.getCustomerId(),
                order.getStatus(),
                order.getCreatedAt(),
                new ArrayList<>()
        );

        List<OrderItemEntity> itemEntities = order.getItems() != null
                ? order.getItems().stream()
                .map(item -> new OrderItemEntity(item.getProductId(), item.getQuantity(), entity))
                .toList()
                : new ArrayList<>();

        OrderEntity entityToSave = new OrderEntity(
                order.getId(),
                order.getCustomerId(),
                order.getStatus(),
                order.getCreatedAt(),
                itemEntities
        );

        log.debug("Persistindo pedido {} na base de dados.", order.getId());
        OrderEntity saved = repository.save(entityToSave);

        List<OrderItem> domainItems = saved.getItems() != null ? saved.getItems().stream()
                .map(itemEntity -> new OrderItem(itemEntity.getProductId(), itemEntity.getQuantity()))
                .toList() : new ArrayList<>();

        return new Order(
                saved.getId(),
                saved.getCustomerId(),
                saved.getStatus(),
                saved.getCreatedAt(),
                domainItems
        );
    }

    @Override
    @Transactional
    public int updateStatusBatch(Collection<UUID> orderIds, String status) {
        if (orderIds == null || orderIds.isEmpty()) {
            return 0;
        }
        return repository.updateStatusBatch(orderIds, status);
    }
}