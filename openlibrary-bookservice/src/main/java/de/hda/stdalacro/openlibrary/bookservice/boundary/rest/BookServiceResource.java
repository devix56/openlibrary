package de.hda.stdalacro.openlibrary.bookservice.boundary.rest;

import de.hda.stdalacro.openlibrary.bookservice.entity.BookBE;
import de.hda.stdalacro.openlibrary.bookservice.entity.BookRepo;
import de.hda.stdalacro.openlibrary.bookservice.exceptions.BookServiceException;
import de.hda.stdalacro.openlibrary.bookservice.mapper.BookMapper;
import de.hda.stdalacro.openlibrary.generated.model.BookDTO;
import de.hda.stdalacro.openlibrary.generated.model.UpdateBookStatusDTO;
import jakarta.annotation.Nonnull;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static de.hda.stdalacro.openlibrary.common.exception.CommonExceptions.notFoundException;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
@Slf4j
public class BookServiceResource {

    private final BookRepo bookRepo;
    private final BookMapper bookMapper;

    @Cacheable(value = "allBooks")
    @GetMapping
    public List<BookDTO> getAllBooks() {
        log.debug("Received request to get all books");

        return bookRepo.findAllAvailableBooks()
                .stream()
                .map(bookMapper::mapToDTO)
                .toList();
    }

    @PutMapping("/{id}")
    @Transactional
    @Nonnull
    public BookDTO updateBookStatus(@RequestBody @Nonnull final UpdateBookStatusDTO updateBookStatusDTO) {
        log.info("Received request to update book status for book with id {} to status {}",
                updateBookStatusDTO.getId(), updateBookStatusDTO.getStatus());

        final BookBE bookBE = findBook(updateBookStatusDTO.getId());

        bookBE.setStatus(updateBookStatusDTO.getStatus());
        final BookBE updatedBook = bookRepo.save(bookBE);

        return bookMapper.mapToDTO(updatedBook);
    }

    @Nonnull
    private BookBE findBook(@Nonnull final String id) {
        return bookRepo.findById(id)
                .orElseThrow(() -> notFoundException(BookServiceException.class, "Book", id));
    }
}
