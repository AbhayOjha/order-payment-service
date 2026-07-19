package com.abhay.orderpayment.repository;

import com.abhay.orderpayment.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
