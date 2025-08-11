package com.ibardo.spring_shop.controller;

import com.ibardo.spring_shop.exception.ResourceNotFoundException;
import com.ibardo.spring_shop.model.Cart;
import com.ibardo.spring_shop.model.User;
import com.ibardo.spring_shop.repository.CartRepository;
import com.ibardo.spring_shop.response.ApiResponse;
import com.ibardo.spring_shop.service.cart.ICartItemService;
import com.ibardo.spring_shop.service.cart.ICartService;
import com.ibardo.spring_shop.service.user.UserService;
import io.jsonwebtoken.JwtException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@RestController
@RequestMapping("${api.prefix}/cartItems")
public class CartItemController {

    private final ICartItemService cartItemService;
    private final ICartService cartService;
    private final CartRepository cartRepository;

    private final UserService userService;


    public CartItemController(ICartItemService cartItemService, ICartService cartService, CartRepository cartRepository, UserService userService) {
        this.cartItemService = cartItemService;
        this.cartService = cartService;
        this.cartRepository = cartRepository;
        this.userService = userService;
    }

    @PostMapping("/item/add")
    public ResponseEntity<ApiResponse> addItemToCart( @RequestParam Long productId, @RequestParam Integer quantity)
    {
        try {
           User user = userService.getAuthenticatedUser();
           Cart cart = cartService.initializeNewCart(user);


            cartItemService.addItemToCart(cart.getId(), productId, quantity);
            return ResponseEntity.ok(new ApiResponse("Added", null));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (JwtException e){
            return ResponseEntity.status(UNAUTHORIZED).body(new ApiResponse(e.getMessage(), null));
        }
    }

@DeleteMapping("/cart/{cartId}/item/{itemId}/remove")
    public ResponseEntity<ApiResponse> removeItemFromCart(@PathVariable Long cartId, @PathVariable Long itemId){
        try {
            cartItemService.removeItemFromCart(cartId, itemId);
            return ResponseEntity.ok(new ApiResponse("Removed", null));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }


    @PutMapping("/cart/{cartId}/item/{itemId}/update")
    public ResponseEntity<ApiResponse> updateItemQuantity(
            @PathVariable Long cartId,
            @PathVariable Long itemId,
            @RequestParam Integer quantity) {
        cartItemService.updateItemQuantity(cartId, itemId, quantity);
        return ResponseEntity.ok(new ApiResponse("Updated", null));

    }





}
