package de.hda.stdalacro.openlibrary.bookservice.mapper;

import de.hda.stdalacro.openlibrary.bookservice.entity.LoanBE;
import de.hda.stdalacro.openlibrary.generated.model.CreateLoanDTO;
import de.hda.stdalacro.openlibrary.generated.model.LoanDTO;
import de.hda.stdalacro.openlibrary.generated.model.LoanStatus;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-02-23T18:07:38+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class LoanMapperImpl implements LoanMapper {

    @Override
    public LoanBE mapToBE(CreateLoanDTO createLoanDTO) {
        if ( createLoanDTO == null ) {
            return null;
        }

        LoanBE.LoanBEBuilder loanBE = LoanBE.builder();

        loanBE.userId( createLoanDTO.getUserId() );
        loanBE.bookId( createLoanDTO.getBookId() );

        loanBE.loanDate( java.time.LocalDateTime.now() );
        loanBE.status( LoanStatus.ACTIVE );

        return loanBE.build();
    }

    @Override
    public LoanDTO mapToDTO(LoanBE loanBE) {
        if ( loanBE == null ) {
            return null;
        }

        LoanDTO loanDTO = new LoanDTO();

        loanDTO.setLoanDate( mapToOffsetDateTime( loanBE.getLoanDate() ) );
        loanDTO.setUserId( loanBE.getUserId() );
        loanDTO.setBookId( loanBE.getBookId() );
        loanDTO.setStatus( loanBE.getStatus() );
        loanDTO.setId( loanBE.getId() );

        return loanDTO;
    }
}
