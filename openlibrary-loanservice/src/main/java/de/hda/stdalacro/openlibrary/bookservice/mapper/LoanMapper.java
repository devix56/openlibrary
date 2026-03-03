package de.hda.stdalacro.openlibrary.bookservice.mapper;

import de.hda.stdalacro.openlibrary.generated.model.CreateLoanDTO;
import de.hda.stdalacro.openlibrary.generated.model.LoanDTO;
import de.hda.stdalacro.openlibrary.bookservice.entity.LoanBE;
import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

@Mapper(componentModel = "spring")
public interface LoanMapper {

    @Mapping(target = "loanDate", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "status", constant = "ACTIVE")
    LoanBE mapToBE(@Nonnull final CreateLoanDTO createLoanDTO);

    @Mapping(target = "loanDate", qualifiedByName = "mapToOffsetDateTime")
    LoanDTO mapToDTO(@Nonnull final LoanBE loanBE);

    default List<LoanDTO> mapToDTOs(@Nonnull final List<LoanBE> loanBES) {
        final List<LoanDTO> loanDTOS = new ArrayList<>();
        for(final LoanBE l : loanBES) {
            loanDTOS.add(mapToDTO(l));
        }
        return loanDTOS;
    }

    @Named("mapToOffsetDateTime")
    default OffsetDateTime mapToOffsetDateTime(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return OffsetDateTime.of(localDateTime, ZoneOffset.ofHours(2));
    }
}
