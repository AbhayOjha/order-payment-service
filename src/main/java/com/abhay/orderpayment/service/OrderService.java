package com.abhay.orderpayment.service;

import com.abhay.orderpayment.dto.CreateOrderRequest;
import com.abhay.orderpayment.dto.OrderCreatedEvent;
import com.abhay.orderpayment.kafka.OrderEventProducer;
import com.abhay.orderpayment.model.Order;
import com.abhay.orderpayment.model.OrderStatus;
import com.abhay.orderpayment.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;

    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        Order order = Order.builder()
                .product(request.getProduct())
                .quantity(request.getQuantity())
                .amount(request.getAmount())
                .status(OrderStatus.CREATED)
                .build();

        Order saved = orderRepository.save(order);

        orderEventProducer.publishOrderCreated(new OrderCreatedEvent(saved.getId(), saved.getAmount()));

        return saved;
    }

    public Order getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Order not found with id: " + id));
    }

    public Iterable<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional
    public void applyPaymentResult(Long orderId, boolean success) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("Order not found with id: " + orderId));

        order.setStatus(success ? OrderStatus.PAID : OrderStatus.PAYMENT_FAILED);
        orderRepository.save(order);
    }
}
