package com.abhay.orderpayment.kafka;

import com.abhay.orderpayment.dto.PaymentProcessedEvent;
import com.abhay.orderpayment.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderStatusConsumer {

    private final OrderService orderService;

    @KafkaListener(topics = "${app.kafka.topic.payment-processed}", groupId = "order-status-group")
    public void handlePaymentProcessed(PaymentProcessedEvent event) {
        log.info("Received PaymentProcessedEvent for orderId={}, success={}", event.getOrderId(), event.isSuccess());

        orderService.applyPaymentResult(event.getOrderId(), event.isSuccess());

        // Simulated notification step (email/SMS/push would be wired in here).
        if (event.isSuccess()) {
            log.info("Notification sent to customer: order {} payment confirmed.", event.getOrderId());
        } else {
            log.info("Notification sent to customer: order {} payment failed - {}", event.getOrderId(), event.getReason());
        }
    }
}
