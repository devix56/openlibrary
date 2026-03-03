package de.hda.stdalacro.openlibrary.bookservice.mapper;

import de.hda.stdalacro.openlibrary.bookservice.entity.BookBE;
import de.hda.stdalacro.openlibrary.generated.model.BookDTO;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-02-28T14:00:28+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class BookMapperImpl implements BookMapper {

    @Override
    public BookDTO mapToDTO(BookBE bookBE) {
        if ( bookBE == null ) {
            return null;
        }

        BookDTO bookDTO = new BookDTO();

        bookDTO.setTitle( bookBE.getTitle() );
        bookDTO.setAuthor( bookBE.getAuthor() );
        bookDTO.setStatus( bookBE.getStatus() );
        bookDTO.setId( bookBE.getId() );

        return bookDTO;
    }
}
