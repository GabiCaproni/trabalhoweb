package br.edu.unifal.readingtracker.dto;

public record BookWithReadingDTO(
    BookDTO book,
    ReadingDTO firstReading
) {}