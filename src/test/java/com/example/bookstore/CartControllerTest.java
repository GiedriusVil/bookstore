package com.example.bookstore;

import com.example.bookstore.Dtos.CartResponse;
import com.example.bookstore.Dtos.PaymentResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CartController.class)
class CartControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    CartService service;

    private static CartResponse emptyCart() {
        return new CartResponse(1L, "OPEN", List.of(), null, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    @Test
    void createCart() throws Exception {
        when(service.create()).thenReturn(emptyCart());

        mvc.perform(post("/api/carts"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("OPEN"));
    }

    @Test
    void getCart() throws Exception {
        when(service.get(1L)).thenReturn(emptyCart());

        mvc.perform(get("/api/carts/1")).andExpect(status().isOk());
    }

    @Test
    void getMissingCartReturns404() throws Exception {
        when(service.get(9L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        mvc.perform(get("/api/carts/9")).andExpect(status().isNotFound());
    }

    @Test
    void addItem() throws Exception {
        when(service.addItem(1L, 2L, 3)).thenReturn(emptyCart());

        mvc.perform(post("/api/carts/1/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bookId":2,"quantity":3}"""))
                .andExpect(status().isOk());
    }

    @Test
    void addItemWithZeroQuantityReturns400() throws Exception {
        mvc.perform(post("/api/carts/1/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bookId":2,"quantity":0}"""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateItem() throws Exception {
        when(service.updateItem(1L, 2L, 5)).thenReturn(emptyCart());

        mvc.perform(put("/api/carts/1/items/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"quantity":5}"""))
                .andExpect(status().isOk());
    }

    @Test
    void removeItem() throws Exception {
        when(service.removeItem(1L, 2L)).thenReturn(emptyCart());

        mvc.perform(delete("/api/carts/1/items/2")).andExpect(status().isOk());
    }

    @Test
    void setShipping() throws Exception {
        when(service.setShipping(1L, 2L)).thenReturn(emptyCart());

        mvc.perform(put("/api/carts/1/shipping")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"shippingOptionId":2}"""))
                .andExpect(status().isOk());
    }

    @Test
    void pay() throws Exception {
        when(service.pay(1L, "4111111111111111"))
                .thenReturn(new PaymentResponse(10L, 1L, new BigDecimal("54.99"), "1111", "APPROVED"));

        mvc.perform(post("/api/carts/1/payment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cardNumber":"4111111111111111"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.cardLast4").value("1111"));
    }

    @Test
    void payWithShortCardNumberReturns400() throws Exception {
        mvc.perform(post("/api/carts/1/payment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cardNumber":"123"}"""))
                .andExpect(status().isBadRequest());
    }
}
