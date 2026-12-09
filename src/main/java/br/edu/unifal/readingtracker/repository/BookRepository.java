package br.edu.unifal.readingtracker.repository;

import br.edu.unifal.readingtracker.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByAuthors_Id(Long authorId);
}