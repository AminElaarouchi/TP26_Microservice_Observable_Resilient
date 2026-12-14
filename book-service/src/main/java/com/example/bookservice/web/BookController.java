package com.example.bookservice.web;

import com.example.bookservice.domain.Book;
import com.example.bookservice.service.BookService;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookService service;
    public BookController(BookService service) { this.service = service; }

    @GetMapping
    public List<Book> all() { return service.all(); }

    @PostMapping
    public ResponseEntity<Book> create(@RequestBody BookService.BookInput input) {
        Book created = service.create(input);
        return ResponseEntity.created(URI.create("/api/books/" + created.getId())).body(created);
    }

    @PostMapping("/{id}/borrow")
    public BookService.BorrowResult borrow(@PathVariable long id) { return service.borrow(id); }
}
