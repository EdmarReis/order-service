package org.order.config;

import org.order.core.ports.out.SaveOrderPort;
import org.order.core.usecase.CancelOrderUseCase;
import org.order.core.usecase.CompleteOrderUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrderCompletionConfig {

    @Bean
    public CompleteOrderUseCase completeOrderUseCase(SaveOrderPort orderRepository) {
        return new CompleteOrderUseCase(orderRepository);
    }

    @Bean
    public CancelOrderUseCase cancelOrderUseCase(SaveOrderPort orderRepository) {
        return new CancelOrderUseCase(orderRepository);
    }

}