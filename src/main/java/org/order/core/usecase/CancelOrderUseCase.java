package org.order.core.usecase;

import org.order.core.ports.out.SaveOrderPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public class CancelOrderUseCase {

    private static final Logger log = LoggerFactory.getLogger(CancelOrderUseCase.class);
    private final SaveOrderPort orderRepository;

    public CancelOrderUseCase(SaveOrderPort orderRepository) {
        this.orderRepository = orderRepository;
    }

    public void execute(UUID orderId) {
        log.info("Cancelando o pedido {} no Order Service...", orderId);

        int updated = orderRepository.updateStatus(orderId, "CANCELED");
        if (updated == 0) {
            throw new RuntimeException("Pedido não encontrado no Order Service: " + orderId);
        }

        log.info("Pedido {} atualizado com sucesso para o status CANCELED.", orderId);
    }
}