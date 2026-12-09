package br.edu.unifal.readingtracker.service;

import br.edu.unifal.readingtracker.model.*;
import br.edu.unifal.readingtracker.repository.*;
import br.edu.unifal.readingtracker.dto.BookDTO;
import br.edu.unifal.readingtracker.exception.ApiException;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.unifal.readingtracker.dto.BookWithReadingDTO;
import br.edu.unifal.readingtracker.dto.ReadingDTO;

import java.time.Year;
import java.util.*;



@Service
@Transactional
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final ThemeRepository themeRepository;
    private final ReadingRepository readingRepository;
    private final ReadingService readingService;

    private static final Set<String> FORMS = Set.of(
        "Novel", "Novella", "Short Story",
        "Short Story Collection", "Play", "Essay",
        "Treatise", "Diary", "Graphic Novel"
    );

    private static final Set<String> MODES = Set.of(
        "Prose", "Drama", "Poetry", "Sequential Art"
    );

    private static final Set<String> CONTENTS = Set.of(
        "Fiction", "Non-fiction"
    );

   public BookService(
        BookRepository bookRepository,
        AuthorRepository authorRepository,
        ThemeRepository themeRepository,
        ReadingRepository readingRepository,
        ReadingService readingService) {

    this.bookRepository = bookRepository;
    this.authorRepository = authorRepository;
    this.themeRepository = themeRepository;
    this.readingRepository = readingRepository;
    this.readingService = readingService;
}

    public List<BookDTO> findAll() {

        return bookRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public BookDTO findById(Long id) {

        return toDTO(getBook(id));
    }

    public BookDTO create(BookDTO dto) {

        Book book = new Book();

        fillBook(book, dto);

        return toDTO(bookRepository.save(book));
    }

    public BookDTO update(Long id, BookDTO dto) {

        Book book = getBook(id);

        fillBook(book, dto);

        return toDTO(bookRepository.save(book));
    }

    public void delete(Long id) {

        Book book = getBook(id);

        readingRepository.deleteByBook_Id(id);
        readingRepository.flush();

        bookRepository.delete(book);
    }

    public Book getBook(Long id) {

        return bookRepository.findById(id)
                .orElseThrow(() ->
                    new ApiException(
                        404, "Book not found"
                    )
                );
    }

    private void fillBook(Book book, BookDTO dto) {

        Map<String, String> errors =
            new LinkedHashMap<>();

        if (dto.title() == null ||
                dto.title().isBlank()) {

            errors.put("title", "Title is required");
        }

        Integer year = dto.publicationYear();

        if (year != null &&
                (year == 0 ||
                 year > Year.now().getValue())) {

            errors.put(
                "publicationYear",
                "Invalid publication year"
            );
        }

        if (dto.form() != null &&
                !FORMS.contains(dto.form())) {

            errors.put("form", "Invalid form");
        }

        if (dto.mode() != null &&
                !MODES.contains(dto.mode())) {

            errors.put("mode", "Invalid mode");
        }

        if (dto.content() != null &&
                !CONTENTS.contains(dto.content())) {

            errors.put("content", "Invalid content");
        }

        List<Author> authors = new ArrayList<>();
        List<Theme> themes = new ArrayList<>();

        if (dto.authorIds() != null) {

            for (Long id :
                    new LinkedHashSet<>(dto.authorIds())) {

                if (id == null) {
                    errors.put(
                        "authorIds", "Invalid author"
                    );
                    continue;
                }

                authorRepository.findById(id)
                    .ifPresentOrElse(
                        authors::add,
                        () -> errors.put(
                            "authorIds", "Invalid author"
                        )
                    );
            }
        }

        if (dto.themeIds() != null) {

            Set<Long> unique =
                new LinkedHashSet<>(dto.themeIds());

            if (unique.size() != dto.themeIds().size()) {
                errors.put(
                    "themeIds", "Duplicate themes"
                );
            }

            for (Long id : unique) {

                if (id == null) {
                    errors.put(
                        "themeIds", "Invalid theme"
                    );
                    continue;
                }

                themeRepository.findById(id)
                    .ifPresentOrElse(
                        themes::add,
                        () -> errors.put(
                            "themeIds", "Invalid theme"
                        )
                    );
            }
        }

        if (book.getId() != null && year != null) {

            boolean invalidReading = readingRepository
                .findByBook_Id(book.getId())
                .stream()
                .anyMatch(r ->
                    r.getYearRead() != null &&
                    r.getYearRead() < year
                );

            if (invalidReading) {
                errors.put(
                    "publicationYear",
                    "Publication year exceeds a reading year"
                );
            }
        }

        if (!errors.isEmpty()) {

            throw new ApiException(
                400, "Validation failed", errors
            );
        }

        book.setTitle(dto.title().trim());
        book.setPublicationYear(year);
        book.setForm(dto.form());
        book.setMode(dto.mode());
        book.setContent(dto.content());
        book.setAuthors(authors);
        book.setThemes(themes);
    }

    private BookDTO toDTO(Book book) {

        return new BookDTO(
            book.getId(),
            book.getTitle(),

            book.getAuthors()
                .stream()
                .map(Author::getId)
                .toList(),

            book.getPublicationYear(),
            book.getForm(),
            book.getMode(),
            book.getContent(),

            book.getThemes()
                .stream()
                .map(Theme::getId)
                .toList()
        );
    }
    public BookWithReadingDTO createWithReading(
        BookWithReadingDTO dto) {

    if (dto.book() == null) {
        throw new ApiException(
            400,
            "Validation failed",
            Map.of("book", "Book is required")
        );
    }

    BookDTO book = create(dto.book());

    ReadingDTO reading = null;

    if (dto.firstReading() != null) {
        reading = readingService.create(
            book.id(),
            dto.firstReading()
        );
    }

    return new BookWithReadingDTO(book, reading);
}
}