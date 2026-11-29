package org.order.core.domain;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;

public class Order {
    private UUID id;
    private UUID customerId;
    private String status;
    private LocalDateTime createdAt;
    private List<OrderItem> items;

    public Order(UUID customerId, List<OrderItem> items) {
        this.id = UUID.randomUUID();
        this.customerId = customerId;
        this.status = "CREATED";
        this.createdAt = LocalDateTime.now();
        this.items = items;
    }

    public Order(UUID id, UUID customerId, String status, LocalDateTime createdAt, List<OrderItem> items) {
        this.id = id;
        this.customerId = customerId;
        this.status = status;
        this.createdAt = createdAt;
        this.items = items;
    }

    // <--- Novo método de negócio para alterar o status no domínio
    public void complete() {
        this.status = "COMPLETED";
    }

    public UUID getId() { return id; }
    public UUID customerId() { return customerId; } // ou getCustomerId() conforme seu projeto
    public UUID getCustomerId() { return customerId; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<OrderItem> getItems() { return items; }
}