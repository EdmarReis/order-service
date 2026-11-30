package org.order.adapters.in.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.order.core.usecase.CompleteOrderUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class OrderCompletionConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderCompletionConsumer.class);
    private final CompleteOrderUseCase completeOrderUseCase;
    private final ObjectMapper objectMapper;

    public OrderCompletionConsumer(CompleteOrderUseCase completeOrderUseCase, ObjectMapper objectMapper) {
        this.completeOrderUseCase = completeOrderUseCase;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topics = "order.completed",
            groupId = "order-service-completion-group",
            concurrency = "6",
            containerFactory = "batchFactory"
    )
    public void consumeOrderCompletedBatch(List<ConsumerRecord<String, String>> records) {
        List<UUID> orderIds = new ArrayList<>(records.size());

        for (ConsumerRecord<String, String> record : records) {
            try {
                OrderCompletedPayload payload = objectMapper.readValue(record.value(), OrderCompletedPayload.class);
                if (payload.getOrderId() != null) {
                    orderIds.add(payload.getOrderId());
                }
            } catch (Exception e) {
                log.error("Erro ao desserializar conclusão do pedido no lote (offset {}): {}",
                        record.offset(), e.getMessage(), e);
            }
        }

        if (!orderIds.isEmpty()) {
            completeOrderUseCase.executeBatch(orderIds);
        }
    }

    public static class OrderCompletedPayload {
        private UUID orderId;
        private UUID customerId;

        public UUID getOrderId() { return orderId; }
        public UUID getCustomerId() { return customerId; }
    }
}