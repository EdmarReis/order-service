package org.order.adapters.in.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.order.core.usecase.CompleteOrderUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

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

    @KafkaListener(topics = "order.completed", groupId = "order-service-completion-group", concurrency = "6")
    public void consumeOrderCompleted(
            ConsumerRecord<String, String> record,
            @Header(value = "X-Correlation-ID", required = false) String correlationId) {

        if (correlationId != null && !correlationId.isBlank()) {
            MDC.put("correlationId", correlationId);
        }

        try {
            log.info("Evento [order.completed] capturado no Order Service! Payload: {}", record.value());
            OrderCompletedPayload payload = objectMapper.readValue(record.value(), OrderCompletedPayload.class);

            completeOrderUseCase.execute(payload.getOrderId());

        } catch (Exception e) {
            log.error("Erro ao processar a conclusão do pedido no Order Service: {}", e.getMessage(), e);
        } finally {
            MDC.clear();
        }
    }

    public static class OrderCompletedPayload {
        private UUID orderId;
        private UUID customerId;

        public UUID getOrderId() { return orderId; }
        public UUID getCustomerId() { return customerId; }
    }
}