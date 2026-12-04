package com.fpoly.java6.services;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fpoly.java6.beans.CartBean;
import com.fpoly.java6.beans.OrderBean;
import com.fpoly.java6.entities.CartEntity;
import com.fpoly.java6.entities.CartItemEntity;
import com.fpoly.java6.entities.OrderEntity;
import com.fpoly.java6.entities.OrderItemEntity;
import com.fpoly.java6.entities.ProductEntity;
import com.fpoly.java6.entities.UserEntity;
import com.fpoly.java6.enums.OrderStatus;
import com.fpoly.java6.enums.ProductStatus;
import com.fpoly.java6.jpas.CartItemJPA;
import com.fpoly.java6.jpas.OrderItemJPA;
import com.fpoly.java6.jpas.OrderJPA;
import com.fpoly.java6.jpas.ProductJPA;
import com.fpoly.java6.jpas.UserJPA;
import com.fpoly.java6.response.OrderResponse;

@Service
public class OrderService {
	@Autowired
    private OrderJPA orderJPA;
    @Autowired
    private OrderItemJPA orderItemJPA;
    @Autowired
    private ProductJPA productJPA;
    @Autowired
    private UserJPA userJPA;
    @Autowired
    private CartItemJPA cartItemJPA;

    public void createOrder(OrderBean bean, int userId) {
//    	Lấy thông tin user ở database
//    	Nếu có trả về user
//    	Nếu không => quẳng ra ngoại lệ 
//    	.orElseThrow(() -> new IllegalArgumentException("Người dùng không tồn tại"));
        UserEntity user = userJPA.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Người dùng không tồn tại"));
        
//      Để lấy id của giỏ hàng 
//      Kết hợp với id của order item để kiểm tra
//      Order item có phải của user hiện tại đang đăng nhập không??
        CartEntity cartEntity = user.getCartEntity();
        
//      Lưu lại để tạo đơn hàng
        List<CartItemEntity> cartItemEntities = new ArrayList<CartItemEntity>();
        
        for(int orderItemId : bean.getOrderItemIds()) {
        	Optional<CartItemEntity> orderItemOptional = cartItemJPA
        			.getCartItemByCartIdAndId(cartEntity.getId(), orderItemId);
//        	Nếu isPresent == false => Không có sản phẩm trong giỏ hàng
//        	Ngược lại sẽ thêm vào danh sách sản phẩm cần đặt
        	if(!orderItemOptional.isPresent()) {
        		throw new RuntimeException("Có sản phẩm không tồn tại trong giỏ hàng của user");
        	}else {
        		cartItemEntities.add(orderItemOptional.get());
        	}
        }
        
//      Kiểm tra ở sản phẩm
//      - Sản phẩm còn đủ hàng không?
//      - Sản phẩm còn kinh doanh không?
        
        int totalAmount = 0;
        for(CartItemEntity cartItemEntity : cartItemEntities) {
        	ProductEntity productEntity = cartItemEntity.getProductEntity();
        	if(ProductStatus.getProductStatus(productEntity.getStatus())
        			.equals(ProductStatus.INACTIVE)){
        		throw new RuntimeException("Có sản phẩm đã ngừng kinh doanh");
        	}
        	
        	if(productEntity.getQuantity() < cartItemEntity.getQuantity()) {
        		throw new RuntimeException("Có sản phẩm không đủ số lượng ở kho");
        	}
        	
        	totalAmount += productEntity.getPrice() * cartItemEntity.getQuantity();
        }
        
//      Insert đơn hàng
        OrderEntity orderEntity = new OrderEntity();
        orderEntity.setAddress(bean.getAddress());
        orderEntity.setStatus(0);
        orderEntity.setTotalAmount(totalAmount);
        orderEntity.setCreatedAt(LocalDate.now());
        orderEntity.setUpdatedAt(LocalDate.now());
        orderEntity.setUserEntity(user);
        
//      Lưu đơn hàng
        OrderEntity orderEntitySave = orderJPA.save(orderEntity);
        

        for(CartItemEntity cartItemEntity : cartItemEntities) {
        	ProductEntity productEntity = cartItemEntity.getProductEntity();
        	
//          Insert chi tiết đơn hàng
        	OrderItemEntity orderItemEntity = new OrderItemEntity();
        	orderItemEntity.setQuantity(cartItemEntity.getQuantity());
        	orderItemEntity.setUnitPrice(productEntity.getPrice());
        	orderItemEntity.setProductEntity(productEntity);
        	orderItemEntity.setOrderEntity(orderEntitySave);
        	orderItemJPA.save(orderItemEntity);
        	
//          Xoá các sản phẩm vừa đặt trong giỏ hàng
        	cartItemJPA.delete(cartItemEntity);
        	
//          Trừ số lượng ở sản phẩm
        	productEntity.setQuantity(productEntity.getQuantity() - cartItemEntity.getQuantity());
        	productJPA.save(productEntity);
        }
    }
    
    public List<OrderResponse> getOrderByUserId(int userId){
    	UserEntity user = userJPA.findById(userId).get();
    	
    	List<OrderResponse> orderResponses = new ArrayList<OrderResponse>();
    	
    	for(OrderEntity orderEntity : user.getOrderEntities()) {
    		orderResponses.add(this.convertEntityToResponse(orderEntity));
    	}
    	
    	return orderResponses;
    }
    
    public OrderResponse convertEntityToResponse(OrderEntity orderEntity) {
    	OrderResponse response = new OrderResponse();
    	response.setId(orderEntity.getId());
    	response.setAddress(orderEntity.getAddress());
    	response.setStatus(OrderStatus.getOrderStatus(orderEntity.getStatus()));
    	response.setTotalAmount(String.format("%,d đ", orderEntity.getTotalAmount()));
    	
    	DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    	
    	response.setCreatedAt(formatter.format(orderEntity.getCreatedAt()));
    	response.setUpdatedAt(formatter.format(orderEntity.getUpdatedAt()));
    	return response;
    }
}
