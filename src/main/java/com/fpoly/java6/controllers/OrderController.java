package com.fpoly.java6.controllers;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fpoly.java6.beans.OrderBean;
import com.fpoly.java6.response.DataResponse;
import com.fpoly.java6.services.ErrorServices;
import com.fpoly.java6.services.OrderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/user/orders")
public class OrderController {
    private final OrderService orderService;
    private final ErrorServices errorServices;

    public OrderController(OrderService orderService, ErrorServices errorServices) {
        this.orderService = orderService;
        this.errorServices = errorServices;
    }

    @PostMapping
    public ResponseEntity<DataResponse<Integer>> createOrder(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody(required = false) OrderBean bean, Errors errors) {
        DataResponse<Integer> response = new DataResponse<>();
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
            response.setData(orderService.createOrder(bean, Integer.parseInt(jwt.getSubject())));
        } catch (IllegalArgumentException e) {
            response.setErrors(Map.of("error", Collections.singletonList(e.getMessage())));
            return ResponseEntity.badRequest().body(response);
        }
        response.setSuccess(true);
        response.setMessage("Tạo đơn hàng thành công");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
