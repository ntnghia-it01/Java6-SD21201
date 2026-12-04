package com.fpoly.java6.jpas;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.fpoly.java6.entities.CartItemEntity;
import com.fpoly.java6.entities.OrderItemEntity;

public interface OrderItemJPA extends JpaRepository<OrderItemEntity, Integer> {

}
