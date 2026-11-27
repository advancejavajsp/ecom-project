package com.jsp.ecom_app.controller;

import com.jsp.ecom_app.entity.Cart;
import com.jsp.ecom_app.entity.CartItem;
import com.jsp.ecom_app.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cart-items")
@RequiredArgsConstructor
public class CartItemController {

    private final CartService cartService;

    @GetMapping("/{userId}")
    public ResponseEntity<List<CartItem>> findByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(cartService.getCart(userId).getCartItem());
    }

    @PatchMapping("/{userId}/{productId}/increase")
    public ResponseEntity<Cart> increaseQuantity(@PathVariable Long userId, @PathVariable Long productId) {
        return ResponseEntity.ok(cartService.increaseByOne(userId, productId));
    }

    @PatchMapping("/{userId}/{productId}/decrease")
    public ResponseEntity<Cart> decreaseQuantity(@PathVariable Long userId, @PathVariable Long productId) {
        return ResponseEntity.ok(cartService.decreaseByOne(userId, productId));
    }

    @DeleteMapping("/{userId}/{productId}")
    public ResponseEntity<Cart> removeItem(@PathVariable Long userId, @PathVariable Long productId) {
        return ResponseEntity.ok(cartService.removeItem(userId, productId));
    }
}
