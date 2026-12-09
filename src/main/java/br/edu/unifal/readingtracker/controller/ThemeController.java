package br.edu.unifal.readingtracker.controller;

import br.edu.unifal.readingtracker.dto.ThemeDTO;
import br.edu.unifal.readingtracker.service.ThemeService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/themes")
public class ThemeController {

    private final ThemeService themeService;

    public ThemeController(ThemeService themeService) {
        this.themeService = themeService;
    }

    @GetMapping
    public List<ThemeDTO> findAll() {
        return themeService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ThemeDTO create(@RequestBody ThemeDTO dto) {
        return themeService.create(dto);
    }
}