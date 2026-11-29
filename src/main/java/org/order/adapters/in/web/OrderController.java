package org.order.adapters.in.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.order.adapters.in.web.utils.UuidV5Generator;
import org.order.adapters.out.persistence.OrderEntity;
import org.order.adapters.out.redis.IdempotencyAdapter;
import org.order.core.domain.Order;
import org.order.core.domain.OrderItem;
import org.order.core.ports.in.CreateOrderUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private final CreateOrderUseCase createOrderUseCase;
    private final IdempotencyAdapter idempotencyAdapter;

    public OrderController(CreateOrderUseCase createOrderUseCase, IdempotencyAdapter idempotencyAdapter) {
        this.createOrderUseCase = createOrderUseCase;
        this.idempotencyAdapter = idempotencyAdapter;
    }

    @PostMapping
    public ResponseEntity<?> createOrder(
            @RequestHeader("X-Transaction-ID") String transactionId,
            @RequestBody OrderRequest request) {

        log.info("Recebendo requisição de pedido. Cliente: {}", request.customerId());

        // 1. Gera a chave de idempotência UUID v5 usando cliente + transação
        UUID idempotencyKey = UuidV5Generator.generate(request.customerId(), transactionId);

        // 2. Verifica Idempotência no Redis (evita duplo processamento)
        if (!idempotencyAdapter.lockTransaction(idempotencyKey.toString())) {
            log.warn("Requisição duplicada detectada! Chave: {}", idempotencyKey);
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Transação já processada.");
        }

        // 3. Mapeia os itens do Request (Infra) para o Domínio (Core)
        List<OrderItem> domainItems = request.items().stream()
                .map(itemReq -> new OrderItem(itemReq.productId(), itemReq.quantity()))
                .toList();

        // 4. Executa o Caso de Uso isolado das regras de infraestrutura
        Order order = createOrderUseCase.createOrder(request.customerId(), domainItems);

        // 5. Devolve o status 202 Accepted com o ID do Pedido gerado
        OrderResponse response = new OrderResponse(order.getId(), order.getStatus());
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }
}