package br.edu.unifal.readingtracker.repository;

import br.edu.unifal.readingtracker.model.Theme;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ThemeRepository extends JpaRepository<Theme, Long> {

    boolean existsByNameIgnoreCase(String name);
}