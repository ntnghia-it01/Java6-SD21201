package com.fpoly.java6.controllers;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fpoly.java6.beans.OrderBean;
import com.fpoly.java6.response.DataResponse;
import com.fpoly.java6.response.OrderResponse;
import com.fpoly.java6.services.ErrorServices;
import com.fpoly.java6.services.OrderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/user/orders")
public class OrderController {
	@Autowired
    private OrderService orderService;
	@Autowired
    private ErrorServices errorServices;

    @PostMapping
    @PreAuthorize("hasAuthority('ORDER_CREATE')")
    public ResponseEntity<DataResponse<String>> createOrder(
    		@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody(required = false) OrderBean bean, 
            Errors errors) {
        DataResponse<String> response = new DataResponse<>();
        if (bean == null) {
            response.setErrors(Map.of("requestBody", Collections.singletonList("Request body không được để trống")));
            return ResponseEntity.badRequest().body(response);
        }
        Map<String, List<String>> validationErrors = errorServices.getError(errors);
        if (validationErrors != null) {
            response.setErrors(validationErrors);
            return ResponseEntity.badRequest().body(response);
        }
        try {
        	orderService.createOrder(bean, Integer.parseInt(jwt.getSubject()));
            response.setData(null);
        } catch (IllegalArgumentException e) {
            response.setErrors(Map.of("error", Collections.singletonList(e.getMessage())));
            return ResponseEntity.badRequest().body(response);
        }
        response.setSuccess(true);
        response.setMessage("Tạo đơn hàng thành công");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping
    @PreAuthorize("hasAuthority('ORDER_READ')")
    public ResponseEntity<DataResponse<List<OrderResponse>>> getOrderList(
    		@AuthenticationPrincipal Jwt jwt){
    	DataResponse<List<OrderResponse>> response = new DataResponse<List<OrderResponse>>();
    	response.setSuccess(true);
    	response.setMessage("Danh sách đơn hàng");
    	response.setData(orderService.getOrderByUserId(Integer.parseInt(jwt.getSubject())));
    	
    	return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
