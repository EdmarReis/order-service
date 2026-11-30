package org.order.adapters.in.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.order.core.usecase.CancelOrderUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class OrderCancellationConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderCancellationConsumer.class);
    private final CancelOrderUseCase cancelOrderUseCase;
    private final ObjectMapper objectMapper;

    public OrderCancellationConsumer(CancelOrderUseCase cancelOrderUseCase, ObjectMapper objectMapper) {
        this.cancelOrderUseCase = cancelOrderUseCase;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topics = "order.canceled",
            groupId = "order-service-cancellation-group",
            concurrency = "6",
            containerFactory = "batchFactory"
    )
    public void consumeOrderCanceledBatch(List<ConsumerRecord<String, String>> records) {
        List<UUID> orderIds = new ArrayList<>(records.size());

        for (ConsumerRecord<String, String> record : records) {
            try {
                OrderCanceledPayload payload = objectMapper.readValue(record.value(), OrderCanceledPayload.class);
                if (payload.getOrderId() != null) {
                    orderIds.add(payload.getOrderId());
                }
            } catch (Exception e) {
                log.error("Erro ao desserializar cancelamento do pedido no lote (offset {}): {}",
                        record.offset(), e.getMessage(), e);
            }
        }

        if (!orderIds.isEmpty()) {
            cancelOrderUseCase.executeBatch(orderIds);
        }
    }

    public static class OrderCanceledPayload {
        private UUID orderId;
        private UUID customerId;

        public UUID getOrderId() { return orderId; }
        public UUID getCustomerId() { return customerId; }
    }
}