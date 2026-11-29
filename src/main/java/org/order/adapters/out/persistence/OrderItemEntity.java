package org.order.adapters.out.persistence;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "order_items")
public class OrderItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    // Relacionamento de volta para o OrderEntity
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private OrderEntity order;

    protected OrderItemEntity() {}

    public OrderItemEntity(UUID productId, Integer quantity, OrderEntity order) {
        this.productId = productId;
        this.quantity = quantity;
        this.order = order;
    }

    // Getters
    public UUID getId() { return id; }
    public UUID getProductId() { return productId; }
    public Integer getQuantity() { return quantity; }
    public OrderEntity getOrder() { return order; }
}