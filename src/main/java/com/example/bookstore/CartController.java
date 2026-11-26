package com.example.bookstore;

import com.example.bookstore.Dtos.AddItemRequest;
import com.example.bookstore.Dtos.CartResponse;
import com.example.bookstore.Dtos.PaymentRequest;
import com.example.bookstore.Dtos.PaymentResponse;
import com.example.bookstore.Dtos.ShippingRequest;
import com.example.bookstore.Dtos.UpdateItemRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/carts")
public class CartController {

    private final CartService service;

    public CartController(CartService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CartResponse create(@AuthenticationPrincipal Jwt jwt) {
        return service.create(userId(jwt));
    }

    @GetMapping("/{cartId}")
    public CartResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable Long cartId) {
        return service.get(userId(jwt), cartId);
    }

    @PostMapping("/{cartId}/items")
    public CartResponse addItem(@AuthenticationPrincipal Jwt jwt, @PathVariable Long cartId, @Valid @RequestBody AddItemRequest request) {
        return service.addItem(userId(jwt), cartId, request.bookId(), request.quantity());
    }

    @PutMapping("/{cartId}/items/{bookId}")
    public CartResponse updateItem(@AuthenticationPrincipal Jwt jwt, @PathVariable Long cartId, @PathVariable Long bookId,
                                   @Valid @RequestBody UpdateItemRequest request) {
        return service.updateItem(userId(jwt), cartId, bookId, request.quantity());
    }

    @DeleteMapping("/{cartId}/items/{bookId}")
    public CartResponse removeItem(@AuthenticationPrincipal Jwt jwt, @PathVariable Long cartId, @PathVariable Long bookId) {
        return service.removeItem(userId(jwt), cartId, bookId);
    }

    @PutMapping("/{cartId}/shipping")
    public CartResponse setShipping(@AuthenticationPrincipal Jwt jwt, @PathVariable Long cartId, @Valid @RequestBody ShippingRequest request) {
        return service.setShipping(userId(jwt), cartId, request.shippingOptionId());
    }

    @PostMapping("/{cartId}/payment")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse pay(@AuthenticationPrincipal Jwt jwt, @PathVariable Long cartId, @Valid @RequestBody PaymentRequest request) {
        return service.pay(userId(jwt), cartId, request.cardNumber());
    }

    /** The authenticated user id is the JWT subject. */
    private static Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
