package com.jsp.ecom_app.controller;

import com.jsp.ecom_app.entity.Cart;
import com.jsp.ecom_app.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carts")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping("/{userId}")
    public ResponseEntity<Cart> getCart(@PathVariable Long userId) {
        return ResponseEntity.ok(cartService.getCart(userId));
    }

    @PostMapping("/{userId}/{productId}")
    public ResponseEntity<Cart> addToCart(@PathVariable Long userId,@PathVariable Long productId){

      Cart cart=  cartService.addToCart(userId,productId);

      return ResponseEntity.status(HttpStatus.OK).body(cart);
    }

    @PatchMapping("/{userId}/{productId}")
    public ResponseEntity<Cart> increaseByOne(@PathVariable Long userId,@PathVariable Long productId){

        Cart cart=  cartService.increaseByOne(userId,productId);

        return ResponseEntity.status(HttpStatus.OK).body(cart);
    }

    @PatchMapping("/{userId}/{productId}/decrease")
    public ResponseEntity<Cart> decreaseByOne(@PathVariable Long userId, @PathVariable Long productId) {
        return ResponseEntity.ok(cartService.decreaseByOne(userId, productId));
    }

    @DeleteMapping("/{userId}/{productId}")
    public ResponseEntity<Cart> removeItem(@PathVariable Long userId, @PathVariable Long productId) {
        return ResponseEntity.ok(cartService.removeItem(userId, productId));
    }

    @DeleteMapping("/{userId}/items")
    public ResponseEntity<Cart> clearCart(@PathVariable Long userId) {
        return ResponseEntity.ok(cartService.clearCart(userId));
    }
}
