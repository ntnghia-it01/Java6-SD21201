package com.fpoly.java6;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import com.fpoly.java6.beans.CartBean;
import com.fpoly.java6.beans.OrderBean;
import com.fpoly.java6.jpas.OrderItemJPA;
import com.fpoly.java6.services.OrderService;

@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=none")
class OrderRollbackIntegrationTest {
    @Autowired JdbcTemplate jdbc;
    @Autowired OrderService service;
    @MockitoSpyBean OrderItemJPA items;

    @Test void itemSaveFailureRollsBackOrderInsert() {
        List<Integer> users = jdbc.queryForList("select id from users", Integer.class);
        List<Integer> products = jdbc.queryForList("select id from products where status = 1 and quantity >= 1 and price >= 0", Integer.class);
        org.junit.jupiter.api.Assumptions.assumeFalse(users.isEmpty() || products.isEmpty(), "Cần một user và một sản phẩm đang bán, còn hàng");
        String address = "rollback-test-" + UUID.randomUUID();
        var bean = new OrderBean(); bean.setAddress(address); bean.setOrderItems(List.of(new CartBean(products.get(0), 1)));
        doThrow(new IllegalStateException("simulated item save failure")).when(items).saveAll(any());
        try {
            assertThrows(IllegalStateException.class, () -> service.createOrder(bean, users.get(0)));
            assertEquals(0, jdbc.queryForObject("select count(*) from orders where address = ?", Integer.class, address));
        } finally {
            jdbc.update("delete from orders where address = ?", address);
        }
    }
}
