package com.fpoly.java6.response;

import com.fpoly.java6.enums.OrderStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OrderResponse {
	private int id;
	private String address;
//	Format trước khi trả về 
//	100000 => 100,000 đ 
	private String totalAmount;
	private String createdAt;
	private String updatedAt;
	private int totalQuantity;
	private OrderStatus status;
}
