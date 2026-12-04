package com.fpoly.java6;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.fpoly.java6.controllers.OrderController;
import com.fpoly.java6.entities.UserEntity;
import com.fpoly.java6.jpas.UserJPA;
import com.fpoly.java6.security.SecurityConfig;
import com.fpoly.java6.services.ErrorServices;
import com.fpoly.java6.services.OrderService;

@WebMvcTest(controllers = OrderController.class, properties = {
    "app.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=", "app.jwt.issuer=java6-api"})
@Import({SecurityConfig.class, ErrorServices.class})
class OrderApiTest {
    @Autowired MockMvc mvc;
    @Autowired JwtEncoder encoder;
    @MockitoBean OrderService orders;
    @MockitoBean UserJPA users;
    String bearer;
    @BeforeEach void setup() {
        var now = Instant.now();
        var claims = JwtClaimsSet.builder().issuer("java6-api").subject("7").issuedAt(now).expiresAt(now.plusSeconds(600)).build();
        bearer = "Bearer " + encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        var user = new UserEntity(); user.setId(7); user.setRole(1); user.setStatus((short) 1);
        when(users.findById(7)).thenReturn(Optional.of(user));
    }
    @Test void authenticatedOrderUsesTokenIdentity() throws Exception {
        when(orders.createOrder(any(), eq(7))).thenReturn(42);
        mvc.perform(post("/user/orders").header("Authorization", bearer).contentType(MediaType.APPLICATION_JSON)
            .content("{\"address\":\"Hà Nội\",\"orderItems\":[{\"prodId\":1,\"quantity\":2},{\"prodId\":2,\"quantity\":1}]}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.data").value(42));
        verify(orders).createOrder(any(), eq(7));
    }
    @Test void rejectsMissingAuthentication() throws Exception {
        mvc.perform(post("/user/orders").contentType(MediaType.APPLICATION_JSON)
            .content("{\"address\":\"A\",\"orderItems\":[{\"prodId\":1,\"quantity\":1}]}"))
            .andExpect(status().isUnauthorized());
        verifyNoInteractions(orders);
    }
    @Test void rejectsInvalidBodiesWithoutCallingService() throws Exception {
        String[] bodies = {"null", "{}", "{\"address\":\"  \",\"orderItems\":[{\"prodId\":1,\"quantity\":1}]}",
          "{\"address\":\"A\",\"orderItems\":[]}", "{\"address\":\"A\",\"orderItems\":[null]}",
          "{\"address\":\"A\",\"orderItems\":[{\"prodId\":1,\"quantity\":0}]}",
          "{\"address\":\"A\",\"orderItems\":[{\"prodId\":0,\"quantity\":1}]}",
          "{\"address\":\"A\",\"orderItems\":[{\"prodId\":1,\"quantity\":-1}]}"};
        for (String body : bodies) mvc.perform(post("/user/orders").header("Authorization", bearer)
            .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
        verifyNoInteractions(orders);
    }
    @Test void serviceRejectionIsBadRequest() throws Exception {
        when(orders.createOrder(any(), eq(7))).thenThrow(new IllegalArgumentException("Sản phẩm không tồn tại"));
        mvc.perform(post("/user/orders").header("Authorization", bearer).contentType(MediaType.APPLICATION_JSON)
            .content("{\"address\":\"A\",\"orderItems\":[{\"prodId\":1,\"quantity\":1}]}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.error[0]").value("Sản phẩm không tồn tại"));
    }
}
