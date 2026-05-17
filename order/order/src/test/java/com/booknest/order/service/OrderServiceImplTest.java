package com.booknest.order.service;

import com.booknest.order.client.BookServiceClient;
import com.booknest.order.dto.OrderDto;
import com.booknest.order.entity.Address;
import com.booknest.order.entity.Order;
import com.booknest.order.entity.OrderItem;
import com.booknest.order.exception.BookNestException;
import com.booknest.order.messaging.OrderEventPublisher;
import com.booknest.order.payment.StripePaymentService;
import com.booknest.order.repository.AddressRepository;
import com.booknest.order.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock private OrderRepository orderRepository;
    @Mock private AddressRepository addressRepository;
    @Mock private StripePaymentService stripePaymentService;
    @Mock private OrderEventPublisher orderEventPublisher;
    @Mock private BookServiceClient bookServiceClient;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void placeOrderForCodBuildsOrderAndPublishesEvent() {
        OrderDto.OrderItemRequest itemReq = OrderDto.OrderItemRequest.builder()
                .bookId(101L).bookTitle("Ignored").author("Ignored").price(250.0).quantity(2).build();
        OrderDto.AddressRequest addrReq = OrderDto.AddressRequest.builder()
                .fullName("User").mobileNumber("999").flatNumber("1").city("C").state("S").pincode("123").build();
        OrderDto.PlaceOrderRequest req = OrderDto.PlaceOrderRequest.builder()
                .userId(1L).userEmail("u@example.com").items(List.of(itemReq)).shippingAddress(addrReq)
                .paymentMode(Order.PaymentMode.COD).build();

        BookServiceClient.BookSummary summary = new BookServiceClient.BookSummary();
        summary.setBookId(101L); summary.setTitle("Book A"); summary.setAuthor("Author");
        summary.setPrice(250.0); summary.setStock(10); summary.setActive(true);
        when(bookServiceClient.getBookById(101L)).thenReturn(summary);

        when(addressRepository.save(any(Address.class))).thenAnswer(i -> i.getArgument(0));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> {
            Order o = i.getArgument(0);
            o.setOrderId(999L);
            return o;
        });

        OrderDto.OrderResponse response = orderService.placeOrder(req);

        assertEquals(999L, response.getOrderId());
        assertEquals(500.0, response.getAmountPaid());
        verify(orderEventPublisher, atLeastOnce()).publishOrderPlaced(any());
    }

    @Test
    void changeStatusThrowsForInvalidValue() {
        Order order = Order.builder().orderId(10L).userId(1L).modeOfPayment(Order.PaymentMode.COD).orderStatus(Order.OrderStatus.PLACED).amountPaid(100.0).items(List.of()).build();
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));

        BookNestException ex = assertThrows(BookNestException.class, () -> orderService.changeStatus(10L, "bad-status"));
        assertTrue(ex.getMessage().contains("Invalid order status"));
    }

    @Test
    void cancelOrderThrowsWhenDelivered() {
        Order order = Order.builder().orderId(11L).userId(1L).modeOfPayment(Order.PaymentMode.COD).orderStatus(Order.OrderStatus.DELIVERED).amountPaid(100.0).items(List.of()).build();
        when(orderRepository.findById(11L)).thenReturn(Optional.of(order));

        assertThrows(BookNestException.class, () -> orderService.cancelOrder(11L));
    }

    @Test
    void analyticsExcludesCancelledRevenue() {
        Order placed = Order.builder().orderId(1L).amountPaid(100.0).orderStatus(Order.OrderStatus.PLACED).build();
        Order delivered = Order.builder().orderId(2L).amountPaid(150.0).orderStatus(Order.OrderStatus.DELIVERED).build();
        Order cancelled = Order.builder().orderId(3L).amountPaid(200.0).orderStatus(Order.OrderStatus.CANCELLED).build();
        when(orderRepository.findAll()).thenReturn(List.of(placed, delivered, cancelled));

        OrderDto.AnalyticsResponse analytics = orderService.getAnalytics();
        assertEquals(3L, analytics.getTotalOrders());
        assertEquals(250.0, analytics.getTotalRevenue());
        assertEquals(1L, analytics.getCancelledOrders());
    }
}
