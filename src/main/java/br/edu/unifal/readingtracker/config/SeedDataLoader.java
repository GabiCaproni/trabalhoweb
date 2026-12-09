package br.edu.unifal.readingtracker.config;

import br.edu.unifal.readingtracker.model.*;
import br.edu.unifal.readingtracker.repository.*;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.*;

@Component
public class SeedDataLoader implements CommandLineRunner {

    private final CountryRepository countryRepository;
    private final AuthorRepository authorRepository;
    private final ThemeRepository themeRepository;
    private final BookRepository bookRepository;
    private final ReadingRepository readingRepository;
    private final ObjectMapper mapper;

    public SeedDataLoader(
            CountryRepository countryRepository,
            AuthorRepository authorRepository,
            ThemeRepository themeRepository,
            BookRepository bookRepository,
            ReadingRepository readingRepository,
            ObjectMapper mapper) {

        this.countryRepository = countryRepository;
        this.authorRepository = authorRepository;
        this.themeRepository = themeRepository;
        this.bookRepository = bookRepository;
        this.readingRepository = readingRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {

        if (countryRepository.count() == 0
                && authorRepository.count() == 0
                && themeRepository.count() == 0
                && bookRepository.count() == 0
                && readingRepository.count() == 0) {

            loadSeed();

        } else {
            System.out.println(
                "Database already initialized."
            );
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void loadSeed() throws Exception {

        try (InputStream input = getClass()
                .getResourceAsStream("/seed.json")) {

            if (input == null) {
                throw new IllegalStateException(
                    "seed.json not found"
                );
            }

            JsonNode root = mapper.readTree(input);

            Map<Long, Country> countries = new HashMap<>();
            Map<Long, Author> authors = new HashMap<>();
            Map<Long, Theme> themes = new HashMap<>();
            Map<Long, Book> books = new HashMap<>();

            // 1. Countries

            for (JsonNode node : root.get("countries")) {

                Country country = new Country();

                country.setName(text(node, "name"));

                country = countryRepository.save(country);

                countries.put(
                    node.get("id").asLong(), country
                );
            }

            // 2. Themes

            for (JsonNode node : root.get("themes")) {

                Theme theme = new Theme();

                theme.setName(text(node, "name"));

                theme = themeRepository.save(theme);

                themes.put(
                    node.get("id").asLong(), theme
                );
            }

            // 3. Authors

            for (JsonNode node : root.get("authors")) {

                Author author = new Author();

                author.setName(text(node, "name"));

                Long countryId = longValue(
                    node, "countryId"
                );

                if (countryId != null) {
                    author.setCountry(
                        Objects.requireNonNull(
                            countries.get(countryId)
                        )
                    );
                }

                author.setBirthDate(
                    date(node, "birthDate")
                );

                author.setDeathDate(
                    date(node, "deathDate")
                );

                author = authorRepository.save(author);

                authors.put(
                    node.get("id").asLong(), author
                );
            }

            // 4. Books

            for (JsonNode node : root.get("books")) {

                Book book = new Book();

                book.setTitle(text(node, "title"));

                book.setPublicationYear(
                    integer(node, "publicationYear")
                );

                book.setForm(text(node, "form"));
                book.setMode(text(node, "mode"));
                book.setContent(text(node, "content"));

                List<Author> bookAuthors =
                    new ArrayList<>();

                for (JsonNode id : node.path("authorIds")) {

                    bookAuthors.add(
                        Objects.requireNonNull(
                            authors.get(id.asLong())
                        )
                    );
                }

                List<Theme> bookThemes =
                    new ArrayList<>();

                for (JsonNode id : node.path("themeIds")) {

                    bookThemes.add(
                        Objects.requireNonNull(
                            themes.get(id.asLong())
                        )
                    );
                }

                book.setAuthors(bookAuthors);
                book.setThemes(bookThemes);

                book = bookRepository.save(book);

                books.put(
                    node.get("id").asLong(), book
                );
            }

            // 5. Readings

            for (JsonNode node : root.get("readings")) {

                Reading reading = new Reading();

                Long bookId = longValue(node, "bookId");

                reading.setBook(
                    Objects.requireNonNull(
                        books.get(bookId)
                    )
                );

                reading.setStatus(
                    text(node, "status")
                );

                reading.setYearRead(
                    integer(node, "yearRead")
                );

                if (node.hasNonNull("grade")) {

                    reading.setGrade(
                        node.get("grade").decimalValue()
                    );
                }

                reading.setRecommendedBy(
                    text(node, "recommendedBy")
                );

                reading.setPriority(
                    text(node, "priority")
                );

                reading.setNotes(
                    text(node, "notes")
                );

                readingRepository.save(reading);
            }

            System.out.println("==========================");
            System.out.println("SEED DATA LOADED");
            System.out.println(
                "Countries: " + countryRepository.count()
            );
            System.out.println(
                "Authors: " + authorRepository.count()
            );
            System.out.println(
                "Themes: " + themeRepository.count()
            );
            System.out.println(
                "Books: " + bookRepository.count()
            );
            System.out.println(
                "Readings: " + readingRepository.count()
            );
            System.out.println("==========================");
        } catch (Exception e) {
            throw new IllegalStateException(
                "Failed to load seed data", e
            );
        }
    }

    private String text(JsonNode node, String field) {

        return node.hasNonNull(field)
                ? node.get(field).asText()
                : null;
    }

    private Integer integer(JsonNode node, String field) {

        return node.hasNonNull(field)
                ? node.get(field).asInt()
                : null;
    }

    private Long longValue(JsonNode node, String field) {

        return node.hasNonNull(field)
                ? node.get(field).asLong()
                : null;
    }

    private LocalDate date(JsonNode node, String field) {

        String value = text(node, field);

        return value == null
                ? null
                : LocalDate.parse(value);
 
            }
}