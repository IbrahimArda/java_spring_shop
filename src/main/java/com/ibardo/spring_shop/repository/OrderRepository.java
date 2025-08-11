package com.ibardo.spring_shop.repository;

import com.ibardo.spring_shop.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {


    List<Order> findByUserId(Long userId);
}
