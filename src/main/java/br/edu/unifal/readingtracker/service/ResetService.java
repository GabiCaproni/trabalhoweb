package br.edu.unifal.readingtracker.service;

import br.edu.unifal.readingtracker.config.SeedDataLoader;
import br.edu.unifal.readingtracker.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResetService {

    private final ReadingRepository readingRepository;
    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final ThemeRepository themeRepository;
    private final CountryRepository countryRepository;
    private final SeedDataLoader seedDataLoader;

    public ResetService(
            ReadingRepository readingRepository,
            BookRepository bookRepository,
            AuthorRepository authorRepository,
            ThemeRepository themeRepository,
            CountryRepository countryRepository,
            SeedDataLoader seedDataLoader) {

        this.readingRepository = readingRepository;
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.themeRepository = themeRepository;
        this.countryRepository = countryRepository;
        this.seedDataLoader = seedDataLoader;
    }

    @Transactional(rollbackFor = Exception.class)
    public void reset() throws Exception {

        // Delete in dependency order

        readingRepository.deleteAll();
        readingRepository.flush();

        bookRepository.deleteAll();
        bookRepository.flush();

        authorRepository.deleteAll();
        authorRepository.flush();

        themeRepository.deleteAll();
        themeRepository.flush();

        countryRepository.deleteAll();
        countryRepository.flush();

        // Reload original data

        seedDataLoader.loadSeed();
    }
}