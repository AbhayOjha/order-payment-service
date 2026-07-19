package com.abhay.orderpayment.kafka;

import com.abhay.orderpayment.dto.OrderCreatedEvent;
import com.abhay.orderpayment.dto.PaymentProcessedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PaymentConsumerTest {

    @Mock
    private OrderEventProducer producer;

    @InjectMocks
    private PaymentConsumer paymentConsumer;

    @Test
    void handleOrderCreated_publishesPaymentProcessedEventForSameOrder() throws InterruptedException {
        OrderCreatedEvent event = new OrderCreatedEvent(42L, new BigDecimal("15.00"));

        paymentConsumer.handleOrderCreated(event);

        ArgumentCaptor<PaymentProcessedEvent> captor = ArgumentCaptor.forClass(PaymentProcessedEvent.class);
        verify(producer, times(1)).publishPaymentProcessed(captor.capture());

        assertThat(captor.getValue().getOrderId()).isEqualTo(42L);
    }
}
