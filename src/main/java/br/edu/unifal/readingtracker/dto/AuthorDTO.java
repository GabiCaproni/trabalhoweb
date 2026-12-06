package br.edu.unifal.readingtracker.dto;

import java.time.LocalDate;

public record AuthorDTO(
    Long id,
    String name,
    Long countryId,
    LocalDate birthDate,
    LocalDate deathDate
) {}