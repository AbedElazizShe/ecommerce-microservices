package com.ecommerce.notification;

import com.ecommerce.notification.dto.OrderEventDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

import java.util.function.Consumer;


@Service
@Slf4j
public class OrderEventConsumer {

    @Bean
    public Consumer<OrderEventDto> orderEvent() {
        return orderEventDto -> {
            log.info("Kafka - Received order event {}", orderEventDto);
        };
    }

    @RabbitListener(queues = "${rabbitmq.queue.name}")
    public void handleOrderEvent(
            OrderEventDto orderEvent
    ) {
        System.out.println("RabbitMQ - Received order event: " + orderEvent);
    }
}
