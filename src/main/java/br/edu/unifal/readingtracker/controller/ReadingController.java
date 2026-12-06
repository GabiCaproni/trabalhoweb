package br.edu.unifal.readingtracker.controller;

import br.edu.unifal.readingtracker.dto.ReadingDTO;
import br.edu.unifal.readingtracker.service.ReadingService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ReadingController {

    private final ReadingService readingService;

    public ReadingController(
            ReadingService readingService) {

        this.readingService = readingService;
    }

    @GetMapping("/readings")
    public List<ReadingDTO> findAll() {
        return readingService.findAll();
    }

    @GetMapping("/books/{id}/readings")
    public List<ReadingDTO> findByBook(
            @PathVariable Long id) {

        return readingService.findByBook(id);
    }

    @PostMapping("/books/{id}/readings")
    @ResponseStatus(HttpStatus.CREATED)
    public ReadingDTO create(
            @PathVariable Long id,
            @RequestBody ReadingDTO dto) {

        return readingService.create(id, dto);
    }

    @PutMapping("/readings/{id}")
    public ReadingDTO update(
            @PathVariable Long id,
            @RequestBody ReadingDTO dto) {

        return readingService.update(id, dto);
    }

    @DeleteMapping("/readings/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        readingService.delete(id);
    }
}