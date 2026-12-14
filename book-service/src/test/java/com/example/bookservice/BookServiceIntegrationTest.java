package com.example.bookservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import com.example.bookservice.repo.BookRepository;
import com.example.bookservice.service.BookService;
import com.example.bookservice.service.PricingClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = "spring.profiles.active=dev")
class BookServiceIntegrationTest {
    @Autowired BookService books;
    @Autowired BookRepository repository;
    @MockitoBean PricingClient pricing;

    @Test
    void borrowDecrementsStockAndRejectsFourthRequest() {
        var book = books.create(new BookService.BookInput("Dune", "Herbert", 3));
        when(pricing.getPrice(book.getId())).thenReturn(21.0);
        for (int left = 2; left >= 0; left--) {
            var result = books.borrow(book.getId());
            assertEquals(left, result.stockLeft());
            assertEquals(21.0, result.price());
        }
        assertThrows(IllegalStateException.class, () -> books.borrow(book.getId()));
        assertEquals(0, repository.findById(book.getId()).orElseThrow().getStock());
    }
}
