package com.jsp.ecom_app.service;

import com.jsp.ecom_app.entity.Cart;
import com.jsp.ecom_app.entity.CartItem;
import com.jsp.ecom_app.entity.Product;
import com.jsp.ecom_app.entity.User;
import com.jsp.ecom_app.exception.BusinessRuleViolationException;
import com.jsp.ecom_app.exception.ResourceConflictException;
import com.jsp.ecom_app.exception.ResourceNotFoundException;
import com.jsp.ecom_app.repository.CartRepository;
import com.jsp.ecom_app.repository.ProductRepository;
import com.jsp.ecom_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public Cart addToCart(Long userId, Long productId) {
        User user = getUser(userId);
        Product product = getProduct(productId);
        Cart cart = user.getCart();
        if (cart == null) {
            cart = new Cart();
            cart.setCartItem(new ArrayList<>());
        }
        if (cart.getCartItem() == null) {
            cart.setCartItem(new ArrayList<>());
        }

        CartItem item = findCartItem(cart, productId);
        if (item == null) {
            item = new CartItem();
            item.setProductId(product.getId());
            item.setName(product.getName());
            item.setImageUrl(product.getImageUrl());
            item.setDescription(product.getDescription());
            item.setPrice(product.getPrice());
            item.setCategory(product.getCategory());
            item.setQuantity(0);
            cart.getCartItem().add(item);
        }
        setQuantity(item, product, (long) item.getQuantity() + 1);
        cart.setSubtotal(calculateSubtotal(cart.getCartItem()));
        cart = cartRepository.save(cart);
        user.setCart(cart);
        userRepository.save(user);
        return cart;
    }

    @Transactional(readOnly = true)
    public Cart getCart(Long userId) {
        Cart cart = getUser(userId).getCart();
        if (cart == null) {
            throw new ResourceNotFoundException("Cart not found for user " + userId);
        }
        return cart;
    }

    public Cart increaseByOne(Long userId, Long productId) {
        return changeQuantity(userId, productId, 1);
    }

    public Cart decreaseByOne(Long userId, Long productId) {
        return changeQuantity(userId, productId, -1);
    }

    public Cart removeItem(Long userId, Long productId) {
        User user = getUser(userId);
        Cart cart = requireCart(user, userId);
        boolean removed = cart.getCartItem().removeIf(item -> productId.equals(item.getProductId()));
        if (!removed) {
            throw new ResourceNotFoundException("Product " + productId + " not found in cart");
        }
        cart.setSubtotal(calculateSubtotal(cart.getCartItem()));
        return cartRepository.save(cart);
    }

    public Cart clearCart(Long userId) {
        User user = getUser(userId);
        Cart cart = requireCart(user, userId);
        cart.getCartItem().clear();
        cart.setSubtotal(0.0);
        return cartRepository.save(cart);
    }

    private Cart changeQuantity(Long userId, Long productId, int amount) {
        User user = getUser(userId);
        Cart cart = requireCart(user, userId);
        CartItem item = findCartItem(cart, productId);
        if (item == null) {
            throw new ResourceNotFoundException("Product " + productId + " not found in cart");
        }
        long updatedQuantity = (long) item.getQuantity() + amount;
        if (updatedQuantity < 0) {
            throw new BusinessRuleViolationException("Cart quantity cannot be negative");
        }
        if (updatedQuantity == 0) {
            cart.getCartItem().remove(item);
            cart.setSubtotal(calculateSubtotal(cart.getCartItem()));
            return cartRepository.save(cart);
        }
        Product product = getProduct(productId);
        setQuantity(item, product, updatedQuantity);
        cart.setSubtotal(calculateSubtotal(cart.getCartItem()));
        return cartRepository.save(cart);
    }

    private void setQuantity(CartItem item, Product product, long quantity) {
        if (quantity > product.getQuantity()) {
            throw new ResourceConflictException("Requested quantity exceeds available stock");
        }
        item.setQuantity((int) quantity);
    }

    private Cart requireCart(User user, Long userId) {
        Cart cart = user.getCart();
        if (cart == null || cart.getCartItem() == null) {
            throw new ResourceNotFoundException("Cart not found for user " + userId);
        }
        return cart;
    }

    private CartItem findCartItem(Cart cart, Long productId) {
        return cart.getCartItem().stream()
                .filter(item -> productId.equals(item.getProductId()))
                .findFirst()
                .orElse(null);
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + userId));
    }

    private Product getProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id " + productId));
    }

    private double calculateSubtotal(List<CartItem> items) {
        return items.stream().mapToDouble(item -> item.getPrice() * item.getQuantity()).sum();
    }
}
