package br.edu.unifal.readingtracker.dto;

import java.math.BigDecimal;

public record ReadingDTO(
    Long id,
    Long bookId,
    String status,
    Integer yearRead,
    BigDecimal grade,
    String recommendedBy,
    String priority,
    String notes
) {}