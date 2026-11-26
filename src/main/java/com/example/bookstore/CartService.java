package com.example.bookstore;

import com.example.bookstore.Dtos.CartResponse;
import com.example.bookstore.Dtos.ItemResponse;
import com.example.bookstore.Dtos.PaymentResponse;
import com.example.bookstore.Entities.Book;
import com.example.bookstore.Entities.Cart;
import com.example.bookstore.Entities.CartItem;
import com.example.bookstore.Entities.Payment;
import com.example.bookstore.Entities.ShippingOption;
import com.example.bookstore.Repositories.BookRepository;
import com.example.bookstore.Repositories.CartRepository;
import com.example.bookstore.Repositories.PaymentRepository;
import com.example.bookstore.Repositories.ShippingOptionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class CartService {

    private final CartRepository carts;
    private final BookRepository books;
    private final ShippingOptionRepository shippingOptions;
    private final PaymentRepository payments;

    public CartService(CartRepository carts, BookRepository books,
                       ShippingOptionRepository shippingOptions, PaymentRepository payments) {
        this.carts = carts;
        this.books = books;
        this.shippingOptions = shippingOptions;
        this.payments = payments;
    }

    public CartResponse create(Long userId) {
        Cart cart = new Cart();
        cart.userId = userId;
        return toResponse(carts.save(cart));
    }

    @Transactional(readOnly = true)
    public CartResponse get(Long userId, Long cartId) {
        return toResponse(find(userId, cartId));
    }

    public CartResponse addItem(Long userId, Long cartId, Long bookId, int quantity) {
        Cart cart = findOpen(userId, cartId);
        Book book = books.findById(bookId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
        CartItem item = cart.items.stream().filter(i -> i.book.id.equals(bookId)).findFirst().orElse(null);
        if (item == null) {
            item = new CartItem();
            item.cart = cart;
            item.book = book;
            cart.items.add(item);
        }
        item.quantity += quantity;
        return toResponse(cart);
    }

    public CartResponse updateItem(Long userId, Long cartId, Long bookId, int quantity) {
        Cart cart = findOpen(userId, cartId);
        cart.items.stream().filter(i -> i.book.id.equals(bookId)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not in cart"))
                .quantity = quantity;
        return toResponse(cart);
    }

    public CartResponse removeItem(Long userId, Long cartId, Long bookId) {
        Cart cart = findOpen(userId, cartId);
        if (!cart.items.removeIf(i -> i.book.id.equals(bookId))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not in cart");
        }
        return toResponse(cart);
    }

    public CartResponse setShipping(Long userId, Long cartId, Long shippingOptionId) {
        Cart cart = findOpen(userId, cartId);
        cart.shippingOption = shippingOptions.findById(shippingOptionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shipping option not found"));
        return toResponse(cart);
    }

    /** Fake payment: always approved if the cart has items and a shipping option. */
    public PaymentResponse pay(Long userId, Long cartId, String cardNumber) {
        Cart cart = findOpen(userId, cartId);
        if (cart.items.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart is empty");
        }
        if (cart.shippingOption == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a shipping option first");
        }
        Payment payment = new Payment();
        payment.cartId = cart.id;
        payment.userId = userId;
        payment.amount = toResponse(cart).total();
        payment.cardLast4 = cardNumber.substring(cardNumber.length() - 4);
        payment.status = "APPROVED";
        payment = payments.save(payment);
        cart.status = "PAID";
        return new PaymentResponse(payment.id, cart.id, payment.userId, payment.amount, payment.cardLast4, payment.status);
    }

    /** Finds the cart and makes sure it belongs to the authenticated user. */
    private Cart find(Long userId, Long cartId) {
        Cart cart = carts.findById(cartId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart not found"));
        if (!userId.equals(cart.userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cart belongs to another user");
        }
        return cart;
    }

    private Cart findOpen(Long userId, Long cartId) {
        Cart cart = find(userId, cartId);
        if (!"OPEN".equals(cart.status)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cart is already paid");
        }
        return cart;
    }

    private CartResponse toResponse(Cart cart) {
        List<ItemResponse> items = cart.items.stream()
                .map(i -> new ItemResponse(i.book.id, i.book.title, i.book.price, i.quantity,
                        i.book.price.multiply(BigDecimal.valueOf(i.quantity))))
                .toList();
        BigDecimal itemsTotal = items.stream().map(ItemResponse::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        ShippingOption shipping = cart.shippingOption;
        BigDecimal shippingCost = shipping == null ? BigDecimal.ZERO : shipping.price;
        return new CartResponse(cart.id, cart.userId, cart.status, items, shipping, itemsTotal, shippingCost,
                itemsTotal.add(shippingCost));
    }
}
