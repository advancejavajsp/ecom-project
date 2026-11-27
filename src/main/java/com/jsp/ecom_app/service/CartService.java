package com.jsp.ecom_app.service;

import com.jsp.ecom_app.entity.Cart;
import com.jsp.ecom_app.entity.CartItem;
import com.jsp.ecom_app.entity.Product;
import com.jsp.ecom_app.entity.User;
import com.jsp.ecom_app.exception.DuplicateResourceException;
import com.jsp.ecom_app.exception.ResourceNotFoundException;
import com.jsp.ecom_app.repository.CartRepository;
import com.jsp.ecom_app.repository.ProductRepository;
import com.jsp.ecom_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public Cart addToCart(Long userId, Long productId) {

        //find a user based Id
        Optional<User> op= userRepository.findById(userId);
        if(op.isPresent()){
            //logic
            User user=op.get();
           Cart cart= user.getCart();

             if(cart==null){
                 cart=new Cart();
                 cart.setCartItem(new ArrayList());

             }

            Product product= productRepository.findById(productId)
                    .orElseThrow(()-> new ResourceNotFoundException("product not found") );

            List<CartItem> items=cart.getCartItem();

            for(CartItem item:items){
                if(item.getProductId()==productId){
                    item.setQuantity(item.getQuantity()+1);
                    cart.setSubtotal(calculateSubtotal(items));
                    cartRepository.save(cart);
                    user.setCart(cart);
                    userRepository.save(user);
                    return cart;
                }

            }

            CartItem cartItem=new CartItem();
            cartItem.setProductId(productId);
            cartItem.setName(product.getName());
            cartItem.setPrice(product.getPrice());
            cartItem.setImageUrl(product.getImageUrl());
            cartItem.setDescription(product.getDescription());
            cartItem.setQuantity(1);
            cartItem.setCategory(product.getCategory());
            items.add(cartItem);

            cart.setSubtotal(calculateSubtotal(items));
            cartRepository.save(cart);
            user.setCart(cart);
            userRepository.save(user);
            return cart;


        }
        else{
            throw new ResourceNotFoundException("user not found");
        }
    }

    //
    public Cart increaseByOne(Long userId, Long productId){
      User user=  userRepository.findById(userId).orElseThrow(()->new ResourceNotFoundException("user not found"));

      Cart cart=user.getCart();
      List<CartItem> items=cart.getCartItem();

      for(CartItem cartItem:items){

          if(cartItem.getProductId()==productId){
             Product product= productRepository.findById(productId).orElseThrow();
             if(product.getQuantity()<=cartItem.getQuantity()){
                 throw new DuplicateResourceException("No stock available");
             }
              cartItem.setQuantity( cartItem.getQuantity()+1);
              cartRepository.save(cart);

          }
          cart.setSubtotal(calculateSubtotal(items));
      }
      return cart;
    }






    private double calculateSubtotal(List<CartItem> items){

        double sum=0.0;
        for(CartItem cartItem:items){
            sum=sum+cartItem.getQuantity()* cartItem.getPrice();
        }

        return sum;
    }
}
