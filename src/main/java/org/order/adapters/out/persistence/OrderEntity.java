package org.order.adapters.out.persistence;

import jakarta.persistence.*;
import org.springframework.data.domain.Persistable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class OrderEntity implements Persistable<UUID> {

    @Id
    private UUID id;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // Mudança crítica: mappedBy aponta para o atributo 'order' em OrderItemEntity
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItemEntity> items;

    @Transient
    private boolean isNew = true;

    public OrderEntity() {}

    public OrderEntity(UUID id, UUID customerId, String status, LocalDateTime createdAt, List<OrderItemEntity> items) {
        this.id = id;
        this.customerId = customerId;
        this.status = status;
        this.createdAt = createdAt;
        // Associa cada item ao pedido atual para garantir a bidirecionalidade correta
        if (items != null) {
            this.items = items.stream()
                    .map(item -> new OrderItemEntity(item.getProductId(), item.getQuantity(), this))
                    .toList();
        }
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public UUID getId() { return id; }

    @Override
    public boolean isNew() { return this.isNew; }

    @PostPersist
    @PostLoad
    void markNotNew() { this.isNew = false; }

    public UUID getCustomerId() { return customerId; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<OrderItemEntity> getItems() { return items; }
}