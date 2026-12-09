package br.edu.unifal.readingtracker.service;

import br.edu.unifal.readingtracker.model.Theme;
import br.edu.unifal.readingtracker.dto.ThemeDTO;
import br.edu.unifal.readingtracker.repository.ThemeRepository;
import br.edu.unifal.readingtracker.exception.ApiException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ThemeService {

    private final ThemeRepository themeRepository;

    public ThemeService(
            ThemeRepository themeRepository) {

        this.themeRepository = themeRepository;
    }

    public List<ThemeDTO> findAll() {

        return themeRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public ThemeDTO create(ThemeDTO dto) {

        if (dto.name() == null ||
                dto.name().isBlank()) {

            throw new ApiException(
                400,
                "Validation failed",
                Map.of("name", "Name is required")
            );
        }

        String name = dto.name().trim();

        if (themeRepository.existsByNameIgnoreCase(name)) {

            throw new ApiException(
                409,
                "Theme name already exists"
            );
        }

        Theme theme = new Theme();

        theme.setName(name);

        return toDTO(
            themeRepository.save(theme)
        );
    }

    private ThemeDTO toDTO(Theme theme) {

        return new ThemeDTO(
            theme.getId(),
            theme.getName()
        );
    }
}