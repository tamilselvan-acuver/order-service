package com.acuver.orderservice.service;

import com.acuver.orderservice.avro.OrderCreatedEvent;
import com.acuver.orderservice.entity.Order;
import com.acuver.orderservice.entity.OrderEvent;
import com.acuver.orderservice.kafka.OrderEventProducer;
import com.acuver.orderservice.repository.OrderEventRepository;
import com.acuver.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventRepository orderEventRepository;
    private final ObjectMapper objectMapper;

    private final OrderEventProducer orderEventProducer;

    public OrderService(OrderRepository orderRepository,
                        OrderEventRepository orderEventRepository,
                        ObjectMapper objectMapper,
                        OrderEventProducer orderEventProducer) {
        this.orderRepository = orderRepository;
        this.orderEventRepository = orderEventRepository;
        this.objectMapper = objectMapper;
        this.orderEventProducer = orderEventProducer;
    }

    public Order createOrder(Order order) {


        order.setStatus("CREATED");
        order.setCreatedAt(LocalDateTime.now());


        Order savedOrder = orderRepository.save(order);


        try {
            OrderEvent event = new OrderEvent();
            event.setOrderId(savedOrder.getId());
            event.setEventType("ORDER_CREATED");
            event.setPayload(objectMapper.writeValueAsString(savedOrder));
            event.setCreatedAt(LocalDateTime.now());

            orderEventRepository.save(event);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save order event", e);
        }



        OrderCreatedEvent kafkaEvent = OrderCreatedEvent.newBuilder()
                .setOrderId(savedOrder.getId())
                .setCustomerId(savedOrder.getCustomerId())
                .setProductId(savedOrder.getProductId())
                .setQuantity(savedOrder.getQuantity())
                .setPrice(savedOrder.getPrice())
                .setStatus(savedOrder.getStatus())
                .setCreatedAt(savedOrder.getCreatedAt().toString())
                .build();


        orderEventProducer.sendOrderCreatedEvent(kafkaEvent);

        return savedOrder;
    }
}