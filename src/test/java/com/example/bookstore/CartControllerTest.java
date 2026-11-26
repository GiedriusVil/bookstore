package com.example.bookstore;

import com.example.bookstore.Dtos.CartResponse;
import com.example.bookstore.Dtos.PaymentResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = CartController.class, properties = "app.jwt.secret=test-secret-test-secret-test-secret-123")
@Import(SecurityConfig.class)
class CartControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    CartService service;

    /** Authenticated user with id 7 (the JWT subject). */
    private static RequestPostProcessor user7() {
        return jwt().jwt(j -> j.subject("7")).authorities(new SimpleGrantedAuthority("ROLE_USER"));
    }

    private static CartResponse emptyCart() {
        return new CartResponse(1L, 7L, "OPEN", List.of(), null, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    @Test
    void cartWithoutTokenReturns401() throws Exception {
        mvc.perform(post("/api/carts")).andExpect(status().isUnauthorized());
    }

    @Test
    void createCartForAuthenticatedUser() throws Exception {
        when(service.create(7L)).thenReturn(emptyCart());

        mvc.perform(post("/api/carts").with(user7()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.userId").value(7))
                .andExpect(jsonPath("$.status").value("OPEN"));
    }

    @Test
    void getCart() throws Exception {
        when(service.get(7L, 1L)).thenReturn(emptyCart());

        mvc.perform(get("/api/carts/1").with(user7())).andExpect(status().isOk());
    }

    @Test
    void getMissingCartReturns404() throws Exception {
        when(service.get(7L, 9L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        mvc.perform(get("/api/carts/9").with(user7())).andExpect(status().isNotFound());
    }

    @Test
    void getOtherUsersCartReturns403() throws Exception {
        when(service.get(7L, 2L)).thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN));

        mvc.perform(get("/api/carts/2").with(user7())).andExpect(status().isForbidden());
    }

    @Test
    void addItem() throws Exception {
        when(service.addItem(7L, 1L, 2L, 3)).thenReturn(emptyCart());

        mvc.perform(post("/api/carts/1/items").with(user7())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bookId":2,"quantity":3}"""))
                .andExpect(status().isOk());
    }

    @Test
    void addItemWithZeroQuantityReturns400() throws Exception {
        mvc.perform(post("/api/carts/1/items").with(user7())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bookId":2,"quantity":0}"""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateItem() throws Exception {
        when(service.updateItem(7L, 1L, 2L, 5)).thenReturn(emptyCart());

        mvc.perform(put("/api/carts/1/items/2").with(user7())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"quantity":5}"""))
                .andExpect(status().isOk());
    }

    @Test
    void removeItem() throws Exception {
        when(service.removeItem(7L, 1L, 2L)).thenReturn(emptyCart());

        mvc.perform(delete("/api/carts/1/items/2").with(user7())).andExpect(status().isOk());
    }

    @Test
    void setShipping() throws Exception {
        when(service.setShipping(7L, 1L, 2L)).thenReturn(emptyCart());

        mvc.perform(put("/api/carts/1/shipping").with(user7())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"shippingOptionId":2}"""))
                .andExpect(status().isOk());
    }

    @Test
    void pay() throws Exception {
        when(service.pay(7L, 1L, "4111111111111111"))
                .thenReturn(new PaymentResponse(10L, 1L, 7L, new BigDecimal("54.99"), "1111", "APPROVED"));

        mvc.perform(post("/api/carts/1/payment").with(user7())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cardNumber":"4111111111111111"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.userId").value(7))
                .andExpect(jsonPath("$.cardLast4").value("1111"));
    }

    @Test
    void payWithShortCardNumberReturns400() throws Exception {
        mvc.perform(post("/api/carts/1/payment").with(user7())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cardNumber":"123"}"""))
                .andExpect(status().isBadRequest());
    }
}
