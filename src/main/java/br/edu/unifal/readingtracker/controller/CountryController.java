package br.edu.unifal.readingtracker.controller;

import br.edu.unifal.readingtracker.dto.CountryDTO;
import br.edu.unifal.readingtracker.service.CountryService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/countries")
public class CountryController {

    private final CountryService countryService;

    public CountryController(
            CountryService countryService) {

        this.countryService = countryService;
    }

    @GetMapping
    public List<CountryDTO> findAll() {
        return countryService.findAll();
    }
}