package org.order.adapters.in.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.order.core.usecase.CancelOrderUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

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

    @KafkaListener(topics = "order.canceled", groupId = "order-service-cancellation-group", concurrency = "4")
    public void consumeOrderCanceled(
            ConsumerRecord<String, String> record,
            @Header(value = "X-Correlation-ID", required = false) String correlationId) {

        if (correlationId != null && !correlationId.isBlank()) {
            MDC.put("correlationId", correlationId);
        }

        try {
            log.info("Evento [order.canceled] capturado no Order Service! Payload: {}", record.value());
            OrderCanceledPayload payload = objectMapper.readValue(record.value(), OrderCanceledPayload.class);

            cancelOrderUseCase.execute(payload.getOrderId());

        } catch (Exception e) {
            log.error("Erro ao processar o cancelamento do pedido no Order Service: {}", e.getMessage(), e);
        } finally {
            MDC.clear();
        }
    }

    public static class OrderCanceledPayload {
        private UUID orderId;
        private UUID customerId;

        public UUID getOrderId() { return orderId; }
        public UUID getCustomerId() { return customerId; }
    }
}