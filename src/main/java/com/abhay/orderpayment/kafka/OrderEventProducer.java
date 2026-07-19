package com.abhay.orderpayment.kafka;

import com.abhay.orderpayment.dto.OrderCreatedEvent;
import com.abhay.orderpayment.dto.PaymentProcessedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topic.order-created}")
    private String orderCreatedTopic;

    @Value("${app.kafka.topic.payment-processed}")
    private String paymentProcessedTopic;

    public void publishOrderCreated(OrderCreatedEvent event) {
        log.info("Publishing OrderCreatedEvent for orderId={}", event.getOrderId());
        kafkaTemplate.send(orderCreatedTopic, String.valueOf(event.getOrderId()), event);
    }

    public void publishPaymentProcessed(PaymentProcessedEvent event) {
        log.info("Publishing PaymentProcessedEvent for orderId={}, success={}", event.getOrderId(), event.isSuccess());
        kafkaTemplate.send(paymentProcessedTopic, String.valueOf(event.getOrderId()), event);
    }
}
