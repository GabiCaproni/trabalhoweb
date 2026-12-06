package br.edu.unifal.readingtracker.service;

import br.edu.unifal.readingtracker.model.*;
import br.edu.unifal.readingtracker.repository.*;
import br.edu.unifal.readingtracker.dto.ReadingDTO;
import br.edu.unifal.readingtracker.exception.ApiException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Year;
import java.util.*;

@Service
@Transactional
public class ReadingService {

    private final ReadingRepository readingRepository;
    private final BookRepository bookRepository;

    private static final Set<String> STATUSES = Set.of(
        "Want to read",
        "Reading",
        "Paused",
        "Read",
        "Abandoned"
    );

    private static final Set<String> PRIORITIES = Set.of(
        "Low", "Medium", "High"
    );

    public ReadingService(
            ReadingRepository readingRepository,
            BookRepository bookRepository) {

        this.readingRepository = readingRepository;
        this.bookRepository = bookRepository;
    }

    public List<ReadingDTO> findAll() {

        return readingRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public List<ReadingDTO> findByBook(Long bookId) {

        getBook(bookId);

        return readingRepository
                .findByBook_Id(bookId)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public ReadingDTO create(
            Long bookId, ReadingDTO dto) {

        Book book = getBook(bookId);

        Reading reading = new Reading();

        fillReading(reading, book, dto);

        return toDTO(
            readingRepository.save(reading)
        );
    }

    public ReadingDTO update(
            Long id, ReadingDTO dto) {

        Reading reading = getReading(id);

        if (dto.bookId() != null &&
                !dto.bookId().equals(
                    reading.getBook().getId()
                )) {

            throw new ApiException(
                400,
                "Validation failed",
                Map.of("bookId",
                       "Cannot change the reading book")
            );
        }

        fillReading(
            reading, reading.getBook(), dto
        );

        return toDTO(
            readingRepository.save(reading)
        );
    }

    public void delete(Long id) {

        readingRepository.delete(getReading(id));
    }

    private Reading getReading(Long id) {

        return readingRepository.findById(id)
                .orElseThrow(() ->
                    new ApiException(
                        404, "Reading not found"
                    )
                );
    }

    private Book getBook(Long id) {

        return bookRepository.findById(id)
                .orElseThrow(() ->
                    new ApiException(
                        404, "Book not found"
                    )
                );
    }

    private void fillReading(
            Reading reading,
            Book book,
            ReadingDTO dto) {

        validate(book, dto);

        reading.setBook(book);
        reading.setStatus(dto.status());
        reading.setYearRead(dto.yearRead());
        reading.setGrade(dto.grade());
        reading.setRecommendedBy(dto.recommendedBy());
        reading.setPriority(dto.priority());
        reading.setNotes(dto.notes());
    }

    private void validate(
            Book book, ReadingDTO dto) {

        Map<String, String> errors =
            new LinkedHashMap<>();

        String status = dto.status();

        if (status == null ||
                !STATUSES.contains(status)) {

            errors.put("status", "Invalid status");
        }

        boolean isRead = "Read".equals(status);

        boolean isAbandoned =
            "Abandoned".equals(status);

        boolean isWishlist =
            "Want to read".equals(status);

        Integer year = dto.yearRead();

        if (isRead && year == null) {

            errors.put(
                "yearRead",
                "Year read is required when status is Read"
            );
        }

        if (year != null) {

            if (!isRead && !isAbandoned) {

                errors.put(
                    "yearRead",
                    "Year read is not allowed for this status"
                );

            } else if (year > Year.now().getValue()
                       || year == 0) {

                errors.put(
                    "yearRead", "Invalid reading year"
                );

            } else if (
                book.getPublicationYear() != null &&
                year < book.getPublicationYear()) {

                errors.put(
                    "yearRead",
                    "Reading year precedes publication year"
                );
            }
        }

        BigDecimal grade = dto.grade();

        if (grade != null) {

            if (!isRead && !isAbandoned) {

                errors.put(
                    "grade",
                    "Grade is not allowed for this status"
                );

            } else if (
                grade.compareTo(BigDecimal.ZERO) < 0 ||
                grade.compareTo(BigDecimal.TEN) > 0 ||
                grade.remainder(new BigDecimal("0.5"))
                     .compareTo(BigDecimal.ZERO) != 0) {

                errors.put(
                    "grade",
                    "Grade must be between 0.0 and 10.0 " +
                    "in steps of 0.5"
                );
            }
        }

        if (dto.priority() != null) {

            if (!isWishlist) {

                errors.put(
                    "priority",
                    "Priority is only allowed for Want to read"
                );

            } else if (
                !PRIORITIES.contains(dto.priority())) {

                errors.put(
                    "priority", "Invalid priority"
                );
            }
        }

        if (!errors.isEmpty()) {

            throw new ApiException(
                400, "Validation failed", errors
            );
        }
    }

    private ReadingDTO toDTO(Reading reading) {

        return new ReadingDTO(
            reading.getId(),
            reading.getBook().getId(),
            reading.getStatus(),
            reading.getYearRead(),
            reading.getGrade(),
            reading.getRecommendedBy(),
            reading.getPriority(),
            reading.getNotes()
        );
    }
}