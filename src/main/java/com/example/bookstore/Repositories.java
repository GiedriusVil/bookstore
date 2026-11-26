package com.example.bookstore;

import com.example.bookstore.Entities.AppUser;
import com.example.bookstore.Entities.Book;
import com.example.bookstore.Entities.Cart;
import com.example.bookstore.Entities.Payment;
import com.example.bookstore.Entities.ShippingOption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public final class Repositories {

    private Repositories() {
    }

    public interface UserRepository extends JpaRepository<AppUser, Long> {
        Optional<AppUser> findByEmail(String email);
    }

    public interface BookRepository extends JpaRepository<Book, Long> {
    }

    public interface ShippingOptionRepository extends JpaRepository<ShippingOption, Long> {
    }

    public interface CartRepository extends JpaRepository<Cart, Long> {
    }

    public interface PaymentRepository extends JpaRepository<Payment, Long> {
    }
}
