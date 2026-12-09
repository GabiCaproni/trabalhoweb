package br.edu.unifal.readingtracker.controller;

import br.edu.unifal.readingtracker.dto.BookDTO;
import br.edu.unifal.readingtracker.dto.BookWithReadingDTO;
import br.edu.unifal.readingtracker.service.BookService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public List<BookDTO> findAll() {
        return bookService.findAll();
    }

    @GetMapping("/{id}")
    public BookDTO findById(@PathVariable Long id) {
        return bookService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookDTO create(@RequestBody BookDTO dto) {
        return bookService.create(dto);
    }

    @PutMapping("/{id}")
    public BookDTO update(
            @PathVariable Long id,
            @RequestBody BookDTO dto) {

        return bookService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        bookService.delete(id);
    }

    @PostMapping("/with-reading")
    @ResponseStatus(HttpStatus.CREATED)
    public BookWithReadingDTO createWithReading(
            @RequestBody BookWithReadingDTO dto) {

        return bookService.createWithReading(dto);
    }
}