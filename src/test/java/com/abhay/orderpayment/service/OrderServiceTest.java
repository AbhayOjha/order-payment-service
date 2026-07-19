package com.abhay.orderpayment.service;

import com.abhay.orderpayment.dto.CreateOrderRequest;
import com.abhay.orderpayment.dto.OrderCreatedEvent;
import com.abhay.orderpayment.kafka.OrderEventProducer;
import com.abhay.orderpayment.model.Order;
import com.abhay.orderpayment.model.OrderStatus;
import com.abhay.orderpayment.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderEventProducer orderEventProducer;

    @InjectMocks
    private OrderService orderService;

    private CreateOrderRequest request;

    @BeforeEach
    void setUp() {
        request = new CreateOrderRequest();
        request.setProduct("Wireless Mouse");
        request.setQuantity(2);
        request.setAmount(new BigDecimal("29.99"));
    }

    @Test
    void createOrder_savesOrderAndPublishesEvent() {
        Order savedOrder = Order.builder()
                .id(1L)
                .product("Wireless Mouse")
                .quantity(2)
                .amount(new BigDecimal("29.99"))
                .status(OrderStatus.CREATED)
                .build();

        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        Order result = orderService.createOrder(request);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getStatus()).isEqualTo(OrderStatus.CREATED);

        ArgumentCaptor<OrderCreatedEvent> eventCaptor = ArgumentCaptor.forClass(OrderCreatedEvent.class);
        verify(orderEventProducer, times(1)).publishOrderCreated(eventCaptor.capture());

        OrderCreatedEvent publishedEvent = eventCaptor.getValue();
        assertThat(publishedEvent.getOrderId()).isEqualTo(1L);
        assertThat(publishedEvent.getAmount()).isEqualByComparingTo("29.99");
    }

    @Test
    void getOrder_throwsWhenNotFound() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrder(99L))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining("99");
    }

    @Test
    void applyPaymentResult_marksOrderPaidOnSuccess() {
        Order existing = Order.builder().id(5L).status(OrderStatus.CREATED).build();
        when(orderRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        orderService.applyPaymentResult(5L, true);

        assertThat(existing.getStatus()).isEqualTo(OrderStatus.PAID);
    }

    @Test
    void applyPaymentResult_marksOrderFailedOnFailure() {
        Order existing = Order.builder().id(6L).status(OrderStatus.CREATED).build();
        when(orderRepository.findById(6L)).thenReturn(Optional.of(existing));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        orderService.applyPaymentResult(6L, false);

        assertThat(existing.getStatus()).isEqualTo(OrderStatus.PAYMENT_FAILED);
    }
}
