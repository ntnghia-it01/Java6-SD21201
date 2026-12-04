package com.fpoly.java6.jpas;

import org.springframework.data.jpa.repository.JpaRepository;
import com.fpoly.java6.entities.OrderEntity;

public interface OrderJPA extends JpaRepository<OrderEntity, Integer> {
}
