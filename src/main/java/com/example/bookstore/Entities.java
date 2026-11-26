package com.example.bookstore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** JPA entities kept in one file for simplicity (public fields, no boilerplate). */
public final class Entities {

    private Entities() {
    }

    public enum Role {
        USER, ADMIN
    }

    @Entity
    @Table(name = "app_user")
    public static class AppUser {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        public Long id;
        @Column(unique = true, nullable = false)
        public String email;
        @Column(nullable = false)
        public String passwordHash;
        @Enumerated(EnumType.STRING)
        public Role role = Role.USER;
    }

    @Entity
    public static class Book {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        public Long id;
        public String title;
        public String author;
        public BigDecimal price;
    }

    @Entity
    public static class ShippingOption {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        public Long id;
        public String name;
        public BigDecimal price;
    }

    @Entity
    public static class Cart {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        public Long id;
        public Long userId; // owner, taken from the authenticated JWT
        public String status = "OPEN"; // OPEN or PAID
        @ManyToOne
        public ShippingOption shippingOption;
        @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
        public List<CartItem> items = new ArrayList<>();
    }

    @Entity
    public static class CartItem {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        public Long id;
        @ManyToOne
        public Cart cart;
        @ManyToOne
        public Book book;
        public int quantity;
    }

    @Entity
    public static class Payment {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        public Long id;
        public Long cartId;
        public Long userId;
        public BigDecimal amount;
        public String cardLast4;
        public String status;
        public Instant createdAt = Instant.now();
    }
}
