package com.blueocn.microservices.modules.order.application;

import com.blueocn.microservices.modules.order.domain.Order;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final AmqpTemplate amqpTemplate;
    private static final String ORDER_QUEUE = "order.queue";

    @Autowired
    public OrderService(AmqpTemplate amqpTemplate) {
        this.amqpTemplate = amqpTemplate;
    }

    public void placeOrder(Order order) {
        amqpTemplate.convertAndSend(ORDER_QUEUE, order);
    }
}
