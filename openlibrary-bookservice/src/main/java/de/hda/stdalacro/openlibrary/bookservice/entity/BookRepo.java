package de.hda.stdalacro.openlibrary.bookservice.entity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepo extends JpaRepository<BookBE, String> {

    @Query("SELECT b FROM BookBE b WHERE b.status != 'LOANED'")
    List<BookBE> findAllAvailableBooks();
}
