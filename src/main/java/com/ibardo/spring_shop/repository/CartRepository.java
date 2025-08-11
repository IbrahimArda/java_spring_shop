package com.ibardo.spring_shop.repository;

import com.ibardo.spring_shop.model.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<Cart, Long> {


    Cart findByUserId(Long userId);
}
