package com.jsp.ecom_app.service;

import com.jsp.ecom_app.dto.PaymentRequest;
import com.jsp.ecom_app.entity.*;
import com.jsp.ecom_app.exception.ResourceNotFoundException;
import com.jsp.ecom_app.repository.*;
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
    private final OrderItemRepository orderItemRepository;
    private final CartItemRepository cartItemRepository;

    public Order createOrder(Long userId, String address) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("user Not found"));

        Cart cart = user.getCart();
        if (cart == null) {
            throw new ResourceNotFoundException("no items present in cart");
        }
        List<CartItem> cartItems = cart.getCartItem();

        if (cartItems == null || cartItems.isEmpty()) {
            throw new ResourceNotFoundException("no items present in cart");
        }

        Order order = new Order();
        order.setDeliveryAddress(address);
        order.setTotalPrice(cart.getSubtotal());
        order.setStatus(OrderStatus.PENDING);
        order.setPaymentType(PaymentType.PENDING);

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct_id(cartItem.getProductId());
            orderItem.setName(cartItem.getName());
            orderItem.setDescription(cartItem.getDescription());
            orderItem.setImageUrl(cartItem.getImageUrl());
            orderItem.setPrice(cartItem.getPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setCategory(cartItem.getCategory());
            orderItems.add(orderItem);
        }
        orderItemRepository.saveAll(orderItems);

        order.setOrderItems(orderItems);
        orderRepository.save(order);

        List<Order> userOrders = user.getOrders();
        if (userOrders == null) {
            userOrders = new ArrayList<>();
        }
        userOrders.add(order);

        userRepository.save(user);

        return order;
    }


    @Transactional
    public Order placeOrder(Long userId, Long orderId, PaymentRequest paymentRequest) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("user Not found"));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("order Not found"));

        if(order.getStatus().equals(OrderStatus.CONFIRMED)){
            return order;
        }

        if (paymentRequest.getPayment_Status().equalsIgnoreCase("FAILED")) {
            order.setStatus(OrderStatus.CANCELLED);
            orderRepository.save(order);
            throw new IllegalArgumentException("payment failed");
        }

        List<OrderItem> orderItems = order.getOrderItems();


        for (OrderItem orderItem : orderItems) {

            Product product = productRepository.findById(orderItem.getProduct_id())
                    .orElseThrow(() -> new IllegalArgumentException("product not found "));

            if (product.getQuantity() >= orderItem.getQuantity()) {
                product.setQuantity(product.getQuantity() - orderItem.getQuantity());
                productRepository.save(product);
            } else {
                throw new ResourceNotFoundException("low stock");
            }

        }


        Cart cart = user.getCart();
        List<CartItem> cartItems = cart.getCartItem();


        cartItemRepository.deleteAll(cartItems);
        cart.setCartItem(null);

        cartRepository.save(cart);

        order.setOrderItems(orderItems);
        order.setStatus(OrderStatus.CONFIRMED);
        order.setPaymentType(paymentRequest.getType());
        orderRepository.save(order);


        userRepository.save(user);

        return order;

    }
}
