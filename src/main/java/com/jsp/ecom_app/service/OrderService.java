package com.jsp.ecom_app.service;

import com.jsp.ecom_app.dto.PaymentRequest;
import com.jsp.ecom_app.entity.*;
import com.jsp.ecom_app.exception.BusinessRuleViolationException;
import com.jsp.ecom_app.exception.ResourceConflictException;
import com.jsp.ecom_app.exception.ResourceNotFoundException;
import com.jsp.ecom_app.repository.CartRepository;
import com.jsp.ecom_app.repository.ProductRepository;
import com.jsp.ecom_app.repository.OrderRepository;
import com.jsp.ecom_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    @Transactional
    public Order createOrder(Long userId, String address) {
        User user = getUser(userId);
        if (address == null || address.isBlank()) {
            throw new BusinessRuleViolationException("Delivery address is required");
        }

        Cart cart = user.getCart();
        if (cart == null || cart.getCartItem() == null || cart.getCartItem().isEmpty()) {
            throw new BusinessRuleViolationException("Cannot create an order from an empty cart");
        }

        Order order = new Order();
        order.setDeliveryAddress(address.trim());
        order.setTotalPrice(cart.getSubtotal());
        order.setStatus(OrderStatus.PENDING);
        order.setPaymentType(PaymentType.PENDING);
        List<OrderItem> items = new ArrayList<>();
        for (CartItem cartItem : cart.getCartItem()) {
            if (cartItem.getQuantity() == null || cartItem.getQuantity() <= 0) {
                throw new BusinessRuleViolationException("Cart item quantities must be greater than zero");
            }
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct_id(cartItem.getProductId());
            orderItem.setName(cartItem.getName());
            orderItem.setDescription(cartItem.getDescription());
            orderItem.setImageUrl(cartItem.getImageUrl());
            orderItem.setPrice(cartItem.getPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setCategory(cartItem.getCategory());
            items.add(orderItem);
        }
        order.setOrderItems(items);
        order = orderRepository.save(order);

        if (user.getOrders() == null) {
            user.setOrders(new ArrayList<>());
        }
        user.getOrders().add(order);
        userRepository.save(user);
        return order;
    }

    @Transactional(readOnly = true)
    public List<Order> findOrdersByUser(Long userId) {
        User user = getUser(userId);
        return user.getOrders() == null ? List.of() : user.getOrders();
    }

    @Transactional(readOnly = true)
    public Order findOrderByUser(Long userId, Long orderId) {
        return findOrdersByUser(userId).stream()
                .filter(order -> order.getOrderId().equals(orderId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order " + orderId + " not found for user " + userId));
    }

    @Transactional
    public Order placeOrder(Long userId, Long orderId, PaymentRequest paymentRequest) {
        if (paymentRequest == null || paymentRequest.getPayment_Status() == null) {
            throw new BusinessRuleViolationException("Payment status is required");
        }
        User user = getUser(userId);
        Order order = findOrderByUser(userId, orderId);

        if (order.getStatus() == OrderStatus.CONFIRMED) {
            return order;
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new ResourceConflictException("Cancelled orders cannot be placed");
        }
        if (paymentRequest.getPayment_Status().equalsIgnoreCase("FAILED")) {
            order.setStatus(OrderStatus.CANCELLED);
            return orderRepository.save(order);
        }
        if (!paymentRequest.getPayment_Status().equalsIgnoreCase("SUCCESS")
                || paymentRequest.getType() == null
                || paymentRequest.getType() == PaymentType.PENDING) {
            throw new BusinessRuleViolationException("A successful payment and payment type are required");
        }

        for (OrderItem item : order.getOrderItems()) {
            Product product = productRepository.findById(item.getProduct_id())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found with id " + item.getProduct_id()));
            if (product.getQuantity() < item.getQuantity()) {
                throw new ResourceConflictException(
                        "Insufficient stock for product " + product.getId());
            }
            product.setQuantity(product.getQuantity() - item.getQuantity());
        }

        Cart cart = user.getCart();
        if (cart != null && cart.getCartItem() != null) {
            cart.getCartItem().clear();
            cart.setSubtotal(0.0);
            cartRepository.save(cart);
        }
        order.setStatus(OrderStatus.CONFIRMED);
        order.setPaymentType(paymentRequest.getType());
        return orderRepository.save(order);
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + userId));
    }
}
