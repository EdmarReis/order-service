package org.order.core.usecase;

import org.order.core.ports.out.SaveOrderPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public class CompleteOrderUseCase {

    private static final Logger log = LoggerFactory.getLogger(CompleteOrderUseCase.class);
    private final SaveOrderPort orderRepository;

    public CompleteOrderUseCase(SaveOrderPort orderRepository) {
        this.orderRepository = orderRepository;
    }

    public void execute(UUID orderId) {
        log.info("Finalizando o pedido {} no Order Service...", orderId);

        int updated = orderRepository.updateStatus(orderId, "COMPLETED");
        if (updated == 0) {
            throw new RuntimeException("Pedido não encontrado no Order Service: " + orderId);
        }

        log.info("Pedido {} finalizado com sucesso para o status COMPLETED no Order Service.", orderId);
    }
}