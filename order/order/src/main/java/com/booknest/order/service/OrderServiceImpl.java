package com.booknest.order.service;

import com.booknest.order.client.BookServiceClient;
import com.booknest.order.dto.OrderDto;
import com.booknest.order.entity.*;
import com.booknest.order.exception.BookNestException;
import com.booknest.order.messaging.OrderEventPublisher;
import com.booknest.order.messaging.OrderPlacedEvent;
import com.booknest.order.payment.StripePaymentService;
import com.booknest.order.repository.*;
import com.stripe.model.PaymentIntent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final AddressRepository addressRepository;
    private final StripePaymentService stripePaymentService;
    private final OrderEventPublisher orderEventPublisher;
    private final BookServiceClient bookServiceClient;

    @Override
    public OrderDto.PaymentIntentResponse createStripePaymentIntent(OrderDto.PaymentIntentRequest request) {
        double total = calculateTotal(request.getItems());
        PaymentIntent paymentIntent = stripePaymentService.createPaymentIntent(total);
        return OrderDto.PaymentIntentResponse.builder()
                .paymentIntentId(paymentIntent.getId())
                .clientSecret(paymentIntent.getClientSecret())
                .amount(total)
                .currency(paymentIntent.getCurrency())
                .build();
    }

    @Override
    @Transactional
    public OrderDto.OrderResponse placeOrder(OrderDto.PlaceOrderRequest request) {
        if (request.getPaymentMode() == Order.PaymentMode.STRIPE) {
            verifyStripePayment(request.getPaymentReferenceId());
        }

        Address address = buildAddress(request.getUserId(), request.getShippingAddress());
        address = addressRepository.save(address);

        Order order = Order.builder()
                .userId(request.getUserId())
                .modeOfPayment(request.getPaymentMode())
                .shippingAddress(address)
                .orderStatus(Order.OrderStatus.PLACED)
                .build();

        List<OrderItem> items = buildValidatedOrderItems(request.getItems(), order);
        double total = items.stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum();
        order.setAmountPaid(total);
        order.setItems(items);

        Order savedOrder = orderRepository.save(order);
        orderEventPublisher.publishOrderPlaced(OrderPlacedEvent.builder()
                .orderId(savedOrder.getOrderId())
                .userId(savedOrder.getUserId())
                .userEmail(request.getUserEmail())
                .amountPaid(savedOrder.getAmountPaid())
                .modeOfPayment(savedOrder.getModeOfPayment().name())
                .orderStatus(savedOrder.getOrderStatus().name())
                .message("Your order #" + savedOrder.getOrderId() + " has been placed successfully.")
                .build());

        return mapToResponse(savedOrder);
    }

    @Override
    public List<OrderDto.OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public OrderDto.OrderResponse getOrderById(Long orderId) {
        return mapToResponse(findOrderOrThrow(orderId));
    }

    @Override
    public List<OrderDto.OrderResponse> getOrdersByUser(Long userId) {
        return orderRepository.findByUserId(userId).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OrderDto.OrderResponse changeStatus(Long orderId, String status) {
        Order order = findOrderOrThrow(orderId);
        try {
            order.setOrderStatus(Order.OrderStatus.valueOf(status.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new BookNestException("Invalid order status: " + status);
        }
        Order updatedOrder = orderRepository.save(order);
        publishStatusNotification(updatedOrder);
        return mapToResponse(updatedOrder);
    }

    @Override
    @Transactional
    public OrderDto.OrderResponse cancelOrder(Long orderId) {
        Order order = findOrderOrThrow(orderId);
        if (order.getOrderStatus() == Order.OrderStatus.DELIVERED) {
            throw new BookNestException("Delivered orders cannot be cancelled");
        }
        order.setOrderStatus(Order.OrderStatus.CANCELLED);
        Order updatedOrder = orderRepository.save(order);
        publishStatusNotification(updatedOrder);
        return mapToResponse(updatedOrder);
    }

    @Override
    @Transactional
    public void deleteOrder(Long orderId) {
        if (!orderRepository.existsById(orderId)) throw new BookNestException("Order not found: " + orderId);
        orderRepository.deleteById(orderId);
    }

    @Override
    public List<OrderDto.AddressResponse> getAddressesByUser(Long userId) {
        return addressRepository.findByCustomerId(userId).stream().map(this::mapAddressToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OrderDto.AddressResponse saveAddress(Long userId, OrderDto.AddressRequest request) {
        Address address = buildAddress(userId, request);
        return mapAddressToResponse(addressRepository.save(address));
    }

    @Override
    @Transactional
    public void deleteAddress(Long addressId) {
        if (!addressRepository.existsById(addressId)) throw new BookNestException("Address not found");
        addressRepository.deleteById(addressId);
    }

    @Override
    public OrderDto.AnalyticsResponse getAnalytics() {
        List<Order> all = orderRepository.findAll();
        return OrderDto.AnalyticsResponse.builder()
                .totalOrders((long) all.size())
                .totalRevenue(all.stream().filter(o -> o.getOrderStatus() != Order.OrderStatus.CANCELLED)
                        .mapToDouble(Order::getAmountPaid).sum())
                .deliveredOrders(all.stream().filter(o -> o.getOrderStatus() == Order.OrderStatus.DELIVERED).count())
                .cancelledOrders(all.stream().filter(o -> o.getOrderStatus() == Order.OrderStatus.CANCELLED).count())
                .pendingOrders(all.stream().filter(o -> o.getOrderStatus() == Order.OrderStatus.PLACED
                        || o.getOrderStatus() == Order.OrderStatus.CONFIRMED
                        || o.getOrderStatus() == Order.OrderStatus.DISPATCHED).count())
                .build();
    }

    private void verifyStripePayment(String paymentReferenceId) {
        if (paymentReferenceId == null || paymentReferenceId.isBlank()) {
            throw new BookNestException("Stripe paymentReferenceId is required for STRIPE mode");
        }
        PaymentIntent paymentIntent = stripePaymentService.getPaymentIntent(paymentReferenceId);
        if (!"succeeded".equalsIgnoreCase(paymentIntent.getStatus())) {
            throw new BookNestException("Stripe payment is not successful. Current status: " + paymentIntent.getStatus());
        }
    }

    private double calculateTotal(List<OrderDto.OrderItemRequest> items) {
        return items.stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum();
    }

    private List<OrderItem> buildValidatedOrderItems(List<OrderDto.OrderItemRequest> requestItems, Order order) {
        return requestItems.stream().map(item -> {
            BookServiceClient.BookSummary book = bookServiceClient.getBookById(item.getBookId());
            if (book == null) {
                throw new BookNestException("Unable to fetch book details for bookId: " + item.getBookId());
            }
            if (Boolean.FALSE.equals(book.getActive())) {
                throw new BookNestException("Book is inactive: " + item.getBookId());
            }
            if (book.getStock() == null || book.getStock() < item.getQuantity()) {
                throw new BookNestException("Insufficient stock for bookId: " + item.getBookId());
            }
            if (book.getPrice() == null) {
                throw new BookNestException("Book price not available for bookId: " + item.getBookId());
            }

            return OrderItem.builder()
                    .bookId(book.getBookId())
                    .bookTitle(book.getTitle())
                    .author(book.getAuthor())
                    .price(book.getPrice())
                    .quantity(item.getQuantity())
                    .coverImageUrl(book.getCoverImageUrl())
                    .order(order)
                    .build();
        }).collect(Collectors.toList());
    }

    private Order findOrderOrThrow(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new BookNestException("Order not found: " + orderId));
    }

    private Address buildAddress(Long userId, OrderDto.AddressRequest req) {
        return Address.builder()
                .customerId(userId)
                .fullName(req.getFullName())
                .mobileNumber(req.getMobileNumber())
                .flatNumber(req.getFlatNumber())
                .city(req.getCity())
                .state(req.getState())
                .pincode(req.getPincode())
                .defaultAddress(req.isDefaultAddress())
                .build();
    }

    private OrderDto.OrderResponse mapToResponse(Order order) {
        List<OrderDto.OrderItemResponse> items = order.getItems().stream()
                .map(i -> OrderDto.OrderItemResponse.builder()
                        .itemId(i.getItemId()).bookId(i.getBookId())
                        .bookTitle(i.getBookTitle()).author(i.getAuthor())
                        .price(i.getPrice()).quantity(i.getQuantity())
                        .subtotal(i.getPrice() * i.getQuantity())
                        .coverImageUrl(i.getCoverImageUrl()).build())
                .collect(Collectors.toList());

        return OrderDto.OrderResponse.builder()
                .orderId(order.getOrderId()).userId(order.getUserId())
                .orderDate(order.getOrderDate()).amountPaid(order.getAmountPaid())
                .modeOfPayment(order.getModeOfPayment().name())
                .orderStatus(order.getOrderStatus().name())
                .invoiceNumber(order.getInvoiceNumber())
                .items(items)
                .shippingAddress(order.getShippingAddress() != null ? mapAddressToResponse(order.getShippingAddress()) : null)
                .build();
    }

    private OrderDto.AddressResponse mapAddressToResponse(Address a) {
        return OrderDto.AddressResponse.builder()
                .addressId(a.getAddressId()).fullName(a.getFullName())
                .mobileNumber(a.getMobileNumber()).flatNumber(a.getFlatNumber())
                .city(a.getCity()).state(a.getState()).pincode(a.getPincode()).build();
    }

    private void publishStatusNotification(Order order) {
        String status = order.getOrderStatus().name();
        String message = switch (order.getOrderStatus()) {
            case CONFIRMED -> "Your order #" + order.getOrderId() + " is confirmed.";
            case DISPATCHED -> "Your order #" + order.getOrderId() + " has been dispatched.";
            case DELIVERED -> "Your order #" + order.getOrderId() + " has been delivered.";
            case CANCELLED -> "Your order #" + order.getOrderId() + " has been cancelled.";
            default -> "Your order #" + order.getOrderId() + " status is now " + status + ".";
        };

        orderEventPublisher.publishOrderPlaced(OrderPlacedEvent.builder()
                .orderId(order.getOrderId())
                .userId(order.getUserId())
                .userEmail(null)
                .amountPaid(order.getAmountPaid())
                .modeOfPayment(order.getModeOfPayment().name())
                .orderStatus(status)
                .message(message)
                .build());
    }
}
