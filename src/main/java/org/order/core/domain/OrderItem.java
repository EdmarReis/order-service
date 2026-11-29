package org.order.core.domain;

import java.util.UUID;

public class OrderItem {
    private UUID productId;
    private Integer quantity;

    public OrderItem(UUID productId, Integer quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }

    public UUID getProductId() { return productId; }
    public Integer getQuantity() { return quantity; }
}
