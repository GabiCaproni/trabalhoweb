package br.edu.unifal.readingtracker.service;

import br.edu.unifal.readingtracker.dto.CountryDTO;
import br.edu.unifal.readingtracker.repository.CountryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CountryService {

    private final CountryRepository countryRepository;

    public CountryService(
            CountryRepository countryRepository) {

        this.countryRepository = countryRepository;
    }

    public List<CountryDTO> findAll() {

        return countryRepository.findAll()
                .stream()
                .map(country -> new CountryDTO(
                    country.getId(),
                    country.getName()
                ))
                .toList();
    }
}