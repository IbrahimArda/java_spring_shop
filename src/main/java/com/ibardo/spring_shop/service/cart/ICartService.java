package com.ibardo.spring_shop.service.cart;

import com.ibardo.spring_shop.model.Cart;
import com.ibardo.spring_shop.model.User;

import java.math.BigDecimal;

public interface ICartService {

     Cart getCart(Long id);
    void clearCart(Long id);
    BigDecimal getTotalPrice(Long id);

    Cart initializeNewCart(User user);

    Cart getCartByUserId(Long userId);
}
