package org.order.core.usecase;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.order.core.domain.Order;
import org.order.core.domain.OrderCreatedEvent;
import org.order.core.domain.OrderItem;
import org.order.core.ports.in.CreateOrderUseCase;
import org.order.core.ports.out.PublishOrderEventPort;
import org.order.core.ports.out.SaveOrderPort;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CreateOrderService implements CreateOrderUseCase {

    private final SaveOrderPort saveOrderPort;
    private final PublishOrderEventPort publishOrderEventPort; // <-- Porta de saída injetada


    // Construtor com as duas dependências
    public CreateOrderService(SaveOrderPort saveOrderPort, PublishOrderEventPort publishOrderEventPort, ObjectMapper objectMapper) {
        this.saveOrderPort = saveOrderPort;
        this.publishOrderEventPort = publishOrderEventPort;
    }

    @Override
    public Order createOrder(java.util.UUID customerId, List<OrderItem> items) {
        // 1. Cria o objeto de domínio do pedido
        Order order = new Order(customerId, items);

        // 2. Salva no banco de dados através da Porta de Saída de Persistência
        Order savedOrder = saveOrderPort.save(order);

        // 3. Cria o Evento de Domínio imutável
        OrderCreatedEvent event = new OrderCreatedEvent(
                savedOrder.getId(),
                savedOrder.getCustomerId(),
                savedOrder.getCreatedAt(),
                items
        );

        // 4. Onde o envio é chamado: Dispara o evento para o Kafka através da Porta de Saída
        publishOrderEventPort.publish(event);

        // 5. Retorna o pedido salvo
        return savedOrder;
    }
}
