package com.example.bookstore;

import com.example.bookstore.Entities.ShippingOption;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public final class Dtos {

    private Dtos() {
    }

    public record BookRequest(@NotBlank String title,
                              @NotBlank String author,
                              @NotNull @DecimalMin("0.01") BigDecimal price) {
    }

    public record AddItemRequest(@NotNull Long bookId, @Min(1) int quantity) {
    }

    public record UpdateItemRequest(@Min(1) int quantity) {
    }

    public record ShippingRequest(@NotNull Long shippingOptionId) {
    }

    public record PaymentRequest(@NotBlank @Size(min = 12, max = 19) String cardNumber) {
    }

    public record ItemResponse(Long bookId, String title, BigDecimal price, int quantity, BigDecimal lineTotal) {
    }

    public record CartResponse(Long id,
                               String status,
                               List<ItemResponse> items,
                               ShippingOption shippingOption,
                               BigDecimal itemsTotal,
                               BigDecimal shippingCost,
                               BigDecimal total) {
    }

    public record PaymentResponse(Long paymentId, Long cartId, BigDecimal amount, String cardLast4, String status) {
    }
}
