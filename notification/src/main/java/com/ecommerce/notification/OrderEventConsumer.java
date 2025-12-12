package com.ecommerce.notification;

import com.ecommerce.notification.dto.OrderEventDto;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;


@Service
public class OrderEventConsumer {

    @RabbitListener(queues = "${rabbitmq.queue.name}")
    public void handleOrderEvent(
            OrderEventDto orderEvent
    ) {
        System.out.println("Received order event: " + orderEvent);
    }
}
