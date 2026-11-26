package com.example.bookstore;

import com.example.bookstore.Entities.Role;
import com.example.bookstore.Entities.ShippingOption;
import jakarta.validation.constraints.Email;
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

    public record RegisterRequest(@NotBlank @Email String email,
                                  @NotBlank @Size(min = 6, max = 72) String password) {
    }

    public record LoginRequest(@NotBlank String email, @NotBlank String password) {
    }

    public record RoleRequest(@NotNull Role role) {
    }

    public record TokenResponse(String token, String tokenType, long expiresInSeconds,
                                Long userId, String email, Role role) {
    }

    public record UserResponse(Long id, String email, Role role) {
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
                               Long userId,
                               String status,
                               List<ItemResponse> items,
                               ShippingOption shippingOption,
                               BigDecimal itemsTotal,
                               BigDecimal shippingCost,
                               BigDecimal total) {
    }

    public record PaymentResponse(Long paymentId, Long cartId, Long userId, BigDecimal amount, String cardLast4,
                                  String status) {
    }
}
