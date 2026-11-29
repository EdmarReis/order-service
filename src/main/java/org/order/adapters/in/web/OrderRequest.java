package org.order.adapters.in.web;

import java.util.List;
import java.util.UUID;

public record OrderRequest(UUID customerId, List<OrderItemRequest> items) {

    // Record aninhado para representar os itens na entrada da API
    public record OrderItemRequest(UUID productId, Integer quantity) {}
}