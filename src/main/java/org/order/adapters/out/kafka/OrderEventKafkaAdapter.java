package org.order.adapters.out.kafka;

import org.order.core.domain.OrderCreatedEvent;
import org.order.core.ports.out.PublishOrderEventPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.util.List; // <--- Import necessário
import java.util.UUID;

@Component
public class OrderEventKafkaAdapter implements PublishOrderEventPort {

    private static final Logger log = LoggerFactory.getLogger(OrderEventKafkaAdapter.class);
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public OrderEventKafkaAdapter(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void publish(OrderCreatedEvent event) {
        String topic = "orders.events";
        String correlationId = MDC.get("correlationId");
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }

        Message<OrderCreatedEvent> message = MessageBuilder
                .withPayload(event)
                .setHeader(KafkaHeaders.TOPIC, topic)
                .setHeader(KafkaHeaders.KEY, event.orderId().toString())
                .setHeader("X-Correlation-ID", correlationId)
                .build();

        // Envio assíncrono puro (Fire-and-Forget) - O Kafka gerencia o batching interno no buffer
        kafkaTemplate.send(message).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("FALHA ao enviar evento para o Kafka. Pedido ID: {}, Erro: {}", event.orderId(), ex.getMessage());
            } else {
                log.debug("Evento enviado com sucesso para a partição {}", result.getRecordMetadata().partition());
            }
        });
    }

}