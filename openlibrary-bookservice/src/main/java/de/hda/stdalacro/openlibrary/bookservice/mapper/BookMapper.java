package de.hda.stdalacro.openlibrary.bookservice.mapper;

import de.hda.stdalacro.openlibrary.bookservice.entity.BookBE;
import de.hda.stdalacro.openlibrary.generated.model.BookDTO;
import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BookMapper {

    BookDTO mapToDTO(@Nonnull final BookBE bookBE);
}
