package com.egorov.springdatatasks.controller;

import com.egorov.springdatatasks.model.Book;
import com.egorov.springdatatasks.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
public class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private BookService bookService;

    @Autowired
    private ObjectMapper objectMapper;

    private Book book1;
    private Book book2;

    @BeforeEach
    void setUp() {
        book1 = new Book("Война и мир", "Лев Толстой", 1869);
        book1.setId(1L);

        book2 = new Book("Преступление и наказание", "Федор Достоевский", 1866);
        book2.setId(2L);
    }

    @Test
    void getAllBooks_ShouldReturnListOfBooks() throws Exception {
        List<Book> books = Arrays.asList(book1, book2);
        when(bookService.getAllBooks()).thenReturn(books);

        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].title").value("Война и мир"))
                .andExpect(jsonPath("$[1].id").value(2L))
                .andExpect(jsonPath("$[1].title").value("Преступление и наказание"));
    }

    @Test
    void getBookById_WhenExists_ShouldReturnBook() throws Exception {
        when(bookService.getBookById(1L)).thenReturn(Optional.of(book1));

        mockMvc.perform(get("/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("Война и мир"));
    }

    @Test
    void createBook_ShouldReturnCreatedBook() throws Exception {
        Book newBook = new Book("Анна Каренина", "Лев Толстой", 1877);
        newBook.setId(3L);

        when(bookService.createBook(any(Book.class))).thenReturn(newBook);

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newBook)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3L))
                .andExpect(jsonPath("$.title").value("Анна Каренина"));
    }

    @Test
    void updateBook_WhenBookExists_ShouldReturnUpdatedBook() throws Exception {
        Book updatedBook = new Book("Война и мир (том 1)", "Лев Толстой", 1869);
        updatedBook.setId(1L);

        when(bookService.updateBook(eq(1L), any(Book.class))).thenReturn(Optional.of(updatedBook));

        mockMvc.perform(put("/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedBook)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Война и мир (том 1)"))
                .andExpect(jsonPath("$.author").value("Лев Толстой"));

        verify(bookService, times(1)).updateBook(eq(1L), any(Book.class));
    }

    @Test
    void updateBook_WhenBookDoesNotExist_ShouldReturn404() throws Exception {
        Book updatedBook = new Book("Несуществующая книга", "Автор", 2000);

        when(bookService.updateBook(eq(99L), any(Book.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/books/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedBook)))
                .andExpect(status().isNotFound());

        verify(bookService, times(1)).updateBook(eq(99L), any(Book.class));
    }

    @Test
    void deleteBook_WhenBookExists_ShouldReturn204() throws Exception {
        when(bookService.deleteBook(1L)).thenReturn(true);

        mockMvc.perform(delete("/books/1"))
                .andExpect(status().isNoContent());

        verify(bookService, times(1)).deleteBook(1L);
    }

    @Test
    void deleteBook_WhenBookDoesNotExist_ShouldReturn404() throws Exception {
        when(bookService.deleteBook(99L)).thenReturn(false);

        mockMvc.perform(delete("/books/99"))
                .andExpect(status().isNotFound());

        verify(bookService, times(1)).deleteBook(99L);
    }
}