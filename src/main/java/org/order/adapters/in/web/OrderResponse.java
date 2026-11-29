package org.order.adapters.in.web;

import java.util.UUID;

public record OrderResponse(UUID orderId, String status) {}
