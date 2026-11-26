package com.example.bookstore;

import com.example.bookstore.Entities.AppUser;
import com.example.bookstore.Entities.Book;
import com.example.bookstore.Entities.Role;
import com.example.bookstore.Entities.ShippingOption;
import com.example.bookstore.Repositories.BookRepository;
import com.example.bookstore.Repositories.ShippingOptionRepository;
import com.example.bookstore.Repositories.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Inserts the admin account, sample books and shipping options on first start (only if missing). */
@Component
public class DataSeeder implements CommandLineRunner {

    private final BookRepository books;
    private final ShippingOptionRepository shippingOptions;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String adminEmail;
    private final String adminPassword;

    public DataSeeder(BookRepository books, ShippingOptionRepository shippingOptions, UserRepository users,
                      PasswordEncoder encoder, @Value("${app.admin.email}") String adminEmail,
                      @Value("${app.admin.password}") String adminPassword) {
        this.books = books;
        this.shippingOptions = shippingOptions;
        this.users = users;
        this.encoder = encoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (users.findByEmail(adminEmail).isEmpty()) {
            AppUser admin = new AppUser();
            admin.email = adminEmail;
            admin.passwordHash = encoder.encode(adminPassword);
            admin.role = Role.ADMIN;
            users.save(admin);
        }
        if (books.count() == 0) {
            books.save(book("Effective Java", "Joshua Bloch", "45.00"));
            books.save(book("Clean Code", "Robert C. Martin", "39.90"));
            books.save(book("Refactoring", "Martin Fowler", "49.50"));
        }
        if (shippingOptions.count() == 0) {
            shippingOptions.save(shipping("Pickup", "0.00"));
            shippingOptions.save(shipping("Standard (3-5 days)", "4.99"));
            shippingOptions.save(shipping("Express (next day)", "12.99"));
        }
    }

    private static Book book(String title, String author, String price) {
        Book b = new Book();
        b.title = title;
        b.author = author;
        b.price = new BigDecimal(price);
        return b;
    }

    private static ShippingOption shipping(String name, String price) {
        ShippingOption s = new ShippingOption();
        s.name = name;
        s.price = new BigDecimal(price);
        return s;
    }
}
