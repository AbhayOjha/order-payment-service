package com.abhay.orderpayment.kafka;

import com.abhay.orderpayment.dto.OrderCreatedEvent;
import com.abhay.orderpayment.dto.PaymentProcessedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Simulates a downstream payment gateway call. In a real system this would
 * call out to a payment provider; here we simulate latency and a ~90%
 * success rate so the event-driven flow can be exercised end to end.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentConsumer {

    private final OrderEventProducer producer;

    @KafkaListener(topics = "${app.kafka.topic.order-created}", groupId = "payment-service-group")
    public void handleOrderCreated(OrderCreatedEvent event) throws InterruptedException {
        log.info("Received OrderCreatedEvent for orderId={}, amount={}", event.getOrderId(), event.getAmount());

        // Simulate processing latency
        Thread.sleep(300);

        boolean success = ThreadLocalRandom.current().nextInt(100) < 90;
        String reason = success ? null : "Card declined by issuing bank";

        producer.publishPaymentProcessed(new PaymentProcessedEvent(event.getOrderId(), success, reason));
    }
}
