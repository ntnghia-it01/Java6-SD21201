package com.fpoly.java6;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.fpoly.java6.beans.CartBean;
import com.fpoly.java6.beans.OrderBean;
import com.fpoly.java6.entities.OrderEntity;
import com.fpoly.java6.entities.OrderItemEntity;
import com.fpoly.java6.entities.ProductEntity;
import com.fpoly.java6.entities.UserEntity;
import com.fpoly.java6.jpas.OrderItemJPA;
import com.fpoly.java6.jpas.OrderJPA;
import com.fpoly.java6.jpas.ProductJPA;
import com.fpoly.java6.jpas.UserJPA;
import com.fpoly.java6.services.OrderService;

class OrderServiceTest {
    private final OrderJPA orders = mock(OrderJPA.class);
    private final OrderItemJPA items = mock(OrderItemJPA.class);
    private final ProductJPA products = mock(ProductJPA.class);
    private final UserJPA users = mock(UserJPA.class);
    private final OrderService service = new OrderService(orders, items, products, users);

    private OrderBean order(CartBean... rows) {
        OrderBean bean = new OrderBean();
        bean.setAddress("  Địa chỉ giao hàng  ");
        bean.setOrderItems(List.of(rows));
        return bean;
    }

    private ProductEntity product(int price, int quantity) {
        ProductEntity product = new ProductEntity();
        product.setId(3);
        product.setPrice(price);
        product.setQuantity(quantity);
        product.setStatus(1);
        return product;
    }

    @Test
    void createsOrderWithServerPriceAndCombinesDuplicateProducts() {
        UserEntity user = new UserEntity();
        ProductEntity product = product(120, 5);
        when(users.findById(7)).thenReturn(Optional.of(user));
        when(products.findById(3)).thenReturn(Optional.of(product));
        service.createOrder(order(new CartBean(3, 2), new CartBean(3, 3)), 7);
        var order = ArgumentCaptor.forClass(OrderEntity.class);
        verify(orders).save(order.capture());
        assertEquals(600, order.getValue().getTotalAmount());
        assertEquals("Địa chỉ giao hàng", order.getValue().getAddress());
        assertSame(user, order.getValue().getUserEntity());
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Iterable<OrderItemEntity>> captured = ArgumentCaptor.forClass(Iterable.class);
        verify(items).saveAll(captured.capture());
        OrderItemEntity item = captured.getValue().iterator().next();
        assertEquals(5, item.getQuantity());
        assertEquals(120, item.getUnitPrice());
        assertSame(order.getValue(), item.getOrderEntity());
        assertEquals(5, product.getQuantity());
    }

    @Test
    void rejectsCombinedQuantityOverStockAndOverflowingTotal() {
        when(users.findById(7)).thenReturn(Optional.of(new UserEntity()));
        when(products.findById(3)).thenReturn(Optional.of(product(Integer.MAX_VALUE, 5)));
        assertThrows(IllegalArgumentException.class,
                () -> service.createOrder(order(new CartBean(3, 3), new CartBean(3, 3)), 7));
        assertThrows(IllegalArgumentException.class,
                () -> service.createOrder(order(new CartBean(3, 2)), 7));
        verify(orders, never()).save(any());
        verify(items, never()).saveAll(any());
    }
}
