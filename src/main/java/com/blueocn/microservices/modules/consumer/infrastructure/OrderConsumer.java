package com.blueocn.microservices.modules.consumer.infrastructure;

import com.blueocn.microservices.modules.order.domain.Order;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class OrderConsumer {
    @RabbitListener(queues = "order.queue")
    public void receiveOrder(Order order) {
        System.out.println("Received order: " + order);
    }
}
