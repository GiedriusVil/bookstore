package com.example.bookstore;

import com.example.bookstore.Entities.Book;
import com.example.bookstore.Repositories.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    BookRepository books;

    private static Book book(long id) {
        Book b = new Book();
        b.id = id;
        b.title = "Clean Code";
        b.author = "Robert C. Martin";
        b.price = new BigDecimal("39.90");
        return b;
    }

    @Test
    void listBooks() throws Exception {
        when(books.findAll()).thenReturn(List.of(book(1)));

        mvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Clean Code"));
    }

    @Test
    void getBook() throws Exception {
        when(books.findById(1L)).thenReturn(Optional.of(book(1)));

        mvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.author").value("Robert C. Martin"));
    }

    @Test
    void getMissingBookReturns404() throws Exception {
        when(books.findById(99L)).thenReturn(Optional.empty());

        mvc.perform(get("/api/books/99")).andExpect(status().isNotFound());
    }

    @Test
    void createBook() throws Exception {
        when(books.save(any(Book.class))).thenReturn(book(1));

        mvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Clean Code","author":"Robert C. Martin","price":39.90}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void createInvalidBookReturns400() throws Exception {
        mvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"","author":"X","price":1}"""))
                .andExpect(status().isBadRequest());
    }
}
