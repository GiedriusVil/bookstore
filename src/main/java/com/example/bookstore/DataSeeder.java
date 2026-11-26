package com.example.bookstore;

import com.example.bookstore.Entities.Book;
import com.example.bookstore.Entities.ShippingOption;
import com.example.bookstore.Repositories.BookRepository;
import com.example.bookstore.Repositories.ShippingOptionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Inserts sample books and shipping options on first start (empty tables only). */
@Component
public class DataSeeder implements CommandLineRunner {

    private final BookRepository books;
    private final ShippingOptionRepository shippingOptions;

    public DataSeeder(BookRepository books, ShippingOptionRepository shippingOptions) {
        this.books = books;
        this.shippingOptions = shippingOptions;
    }

    @Override
    public void run(String... args) {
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
