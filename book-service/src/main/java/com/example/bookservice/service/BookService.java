package com.example.bookservice.service;

import com.example.bookservice.domain.Book;
import com.example.bookservice.repo.BookRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {
    private final BookRepository repo;
    private final PricingClient pricing;

    public BookService(BookRepository repo, PricingClient pricing) {
        this.repo = repo;
        this.pricing = pricing;
    }

    public List<Book> all() { return repo.findAll(); }

    public Book create(BookInput input) {
        if (input.title() == null || input.title().isBlank() || input.author() == null
                || input.author().isBlank() || input.stock() < 0) {
            throw new IllegalArgumentException("Livre invalide");
        }
        if (repo.findByTitle(input.title()).isPresent()) {
            throw new IllegalArgumentException("Titre déjà existant");
        }
        return repo.save(new Book(input.title(), input.author(), input.stock()));
    }

    @Transactional
    public BorrowResult borrow(long id) {
        Book book = repo.findByIdForUpdate(id)
                .orElseThrow(() -> new IllegalArgumentException("Livre introuvable"));
        book.decrementStock();
        double price = pricing.getPrice(id);
        return new BorrowResult(book.getId(), book.getTitle(), book.getStock(), price);
    }

    public record BookInput(String title, String author, int stock) {}
    public record BorrowResult(Long id, String title, int stockLeft, double price) {}
}
