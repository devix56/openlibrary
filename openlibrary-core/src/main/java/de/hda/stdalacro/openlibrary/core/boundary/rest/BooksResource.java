package de.hda.stdalacro.openlibrary.core.boundary.rest;

import de.hda.stdalacro.openlibrary.core.control.BookBA;
import de.hda.stdalacro.openlibrary.generated.api.BooksApi;
import de.hda.stdalacro.openlibrary.generated.model.BookDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Slf4j
public class BooksResource implements BooksApi {

    private final BookBA bookBA;

    @Override
    public ResponseEntity<List<BookDTO>> getAllBooks() {
        final List<BookDTO> allBooks = bookBA.getAllBooksWithRest();
        return ResponseEntity.status(HttpStatus.OK).body(allBooks);
    }
}
