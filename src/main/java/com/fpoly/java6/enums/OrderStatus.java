package com.fpoly.java6.enums;

public enum OrderStatus {
	PENDING(0, "Chờ xác nhận"),
	CONFIRM(1, "Cửa hàng đã xác nhận"),
	DELIVERY(2, "Đang giao hàng"),
	DELIVERED(3, "Đã giao hàng"),
	RECIEIVED(4, "Đã nhận hàng"),
	CANCEL(5, "Huỷ đơn");
	
	private final int value;
	private final String desc;
	
	private OrderStatus(int value, String desc) {
		this.value = value;
		this.desc = desc;
	}

	public int getValue() {
		return value;
	}

	public String getDesc() {
		return desc;
	}
	
	public static OrderStatus getOrderStatus(int status) {
		for(OrderStatus orderStatus : OrderStatus.values()) {
			if(orderStatus.getValue() == status) {
				return orderStatus;
			}
		}
		
		return null;
	}
}
