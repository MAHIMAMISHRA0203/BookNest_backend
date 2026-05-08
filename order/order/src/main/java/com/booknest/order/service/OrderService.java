package com.booknest.order.service;

import com.booknest.order.dto.OrderDto;
import java.util.List;

public interface OrderService {
    OrderDto.PaymentIntentResponse createStripePaymentIntent(OrderDto.PaymentIntentRequest request);
    OrderDto.OrderResponse placeOrder(OrderDto.PlaceOrderRequest request);
    List<OrderDto.OrderResponse> getAllOrders();
    OrderDto.OrderResponse getOrderById(Long orderId);
    List<OrderDto.OrderResponse> getOrdersByUser(Long userId);
    OrderDto.OrderResponse changeStatus(Long orderId, String status);
    OrderDto.OrderResponse cancelOrder(Long orderId);
    void deleteOrder(Long orderId);
    List<OrderDto.AddressResponse> getAddressesByUser(Long userId);
    OrderDto.AddressResponse saveAddress(Long userId, OrderDto.AddressRequest request);
    void deleteAddress(Long addressId);
    OrderDto.AnalyticsResponse getAnalytics();
}
