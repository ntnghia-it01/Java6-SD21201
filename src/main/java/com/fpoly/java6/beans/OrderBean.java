package com.fpoly.java6.beans;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderBean {
    @NotBlank(message = "Địa chỉ không được để trống")
    private String address;

//  Danh sách các id của order item cần đặt hàng 
//    => truy xuất được sản phẩm và số lượng cần mua 
    @NotEmpty(message = "Danh sách sản phẩm không được để trống")
    private List<Integer> orderItemIds;
}
