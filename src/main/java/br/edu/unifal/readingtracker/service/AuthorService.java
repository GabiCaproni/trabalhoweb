package br.edu.unifal.readingtracker.service;

import br.edu.unifal.readingtracker.model.*;
import br.edu.unifal.readingtracker.repository.*;
import br.edu.unifal.readingtracker.dto.AuthorDTO;
import br.edu.unifal.readingtracker.exception.ApiException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class AuthorService {

    private final AuthorRepository authorRepository;
    private final CountryRepository countryRepository;
    private final BookRepository bookRepository;

    public AuthorService(
            AuthorRepository authorRepository,
            CountryRepository countryRepository,
            BookRepository bookRepository) {

        this.authorRepository = authorRepository;
        this.countryRepository = countryRepository;
        this.bookRepository = bookRepository;
    }

    // Listar todos os autores

    public List<AuthorDTO> findAll() {

        return authorRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    // Buscar autor pelo ID

    public AuthorDTO findById(Long id) {

        return toDTO(getAuthor(id));
    }

    // Cadastrar autor

    public AuthorDTO create(AuthorDTO dto) {

        validate(dto, null);

        Author author = new Author();

        fillAuthor(author, dto);

        return toDTO(
            authorRepository.save(author)
        );
    }

    // Atualizar autor

    public AuthorDTO update(
            Long id, AuthorDTO dto) {

        Author author = getAuthor(id);

        validate(dto, id);

        fillAuthor(author, dto);

        return toDTO(
            authorRepository.save(author)
        );
    }

    // Excluir autor

    public void delete(Long id) {

        Author author = getAuthor(id);

        List<Book> books =
            bookRepository.findByAuthors_Id(id);

        if (!books.isEmpty()) {

            String titles = books.stream()
                    .map(Book::getTitle)
                    .collect(Collectors.joining(", "));

            throw new ApiException(
                409,
                "Author is linked to " +
                books.size() +
                (books.size() == 1 ? " book: " : " books: ") +
                titles
            );
        }

        authorRepository.delete(author);
    }

    // Buscar entidade

    private Author getAuthor(Long id) {

        return authorRepository.findById(id)
                .orElseThrow(() ->
                    new ApiException(
                        404, "Author not found"
                    )
                );
    }

    // Preencher os dados do autor

    private void fillAuthor(
            Author author, AuthorDTO dto) {

        author.setName(dto.name().trim());

        author.setBirthDate(dto.birthDate());

        author.setDeathDate(dto.deathDate());

        Country country = null;

        if (dto.countryId() != null) {

            country = countryRepository
                    .findById(dto.countryId())
                    .orElseThrow(() ->
                        new ApiException(
                            400,
                            "Validation failed",
                            Map.of(
                                "countryId",
                                "Invalid country"
                            )
                        )
                    );
        }

        author.setCountry(country);
    }

    // Validações das regras de negócio

    private void validate(
            AuthorDTO dto, Long id) {

        Map<String, String> errors =
            new LinkedHashMap<>();

        if (dto.name() == null ||
                dto.name().isBlank()) {

            errors.put(
                "name",
                "Name is required"
            );

        } else {

            String name = dto.name().trim();

            boolean duplicate = id == null
                ? authorRepository
                    .existsByNameIgnoreCase(name)
                : authorRepository
                    .existsByNameIgnoreCaseAndIdNot(
                        name, id
                    );

            if (duplicate) {

                throw new ApiException(
                    409,
                    "Author name already exists"
                );
            }
        }

        if (dto.birthDate() != null &&
                dto.birthDate().isAfter(
                    LocalDate.now()
                )) {

            errors.put(
                "birthDate",
                "Birth date cannot be in the future"
            );
        }

        if (dto.birthDate() != null &&
                dto.deathDate() != null &&
                !dto.deathDate().isAfter(
                    dto.birthDate()
                )) {

            errors.put(
                "deathDate",
                "Death date must be after birth date"
            );
        }

        if (!errors.isEmpty()) {

            throw new ApiException(
                400,
                "Validation failed",
                errors
            );
        }
    }

    // Converter entidade em DTO

    private AuthorDTO toDTO(Author author) {

        return new AuthorDTO(
            author.getId(),
            author.getName(),

            author.getCountry() == null
                ? null
                : author.getCountry().getId(),

            author.getBirthDate(),
            author.getDeathDate()
        );
    }
}