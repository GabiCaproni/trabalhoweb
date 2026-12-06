package br.edu.unifal.readingtracker.repository;

import br.edu.unifal.readingtracker.model.Reading;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReadingRepository extends JpaRepository<Reading, Long> {

    List<Reading> findByBook_Id(Long bookId);

    long countByBook_Id(Long bookId);

    void deleteByBook_Id(Long bookId);
}